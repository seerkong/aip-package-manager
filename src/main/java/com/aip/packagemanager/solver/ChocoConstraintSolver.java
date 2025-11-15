package com.aip.packagemanager.solver;

import com.aip.packagemanager.model.*;
import org.chocosolver.solver.Model;
import org.chocosolver.solver.Solution;
import org.chocosolver.solver.variables.IntVar;

import java.util.*;

/**
 * Constraint solver using Choco-solver
 */
public class ChocoConstraintSolver {

    /**
     * Solve dependency constraints
     */
    public ResolutionResult solve(Map<String, AipPackage> packages,
                                   List<Dependency> rootDependencies) {

        Model model = new Model("AIP Dependency Resolver");
        Map<String, IntVar> packageVars = new HashMap<>();
        Map<String, List<Version>> packageVersionLists = new HashMap<>();
        Map<String, String> explanations = new HashMap<>();

        // Collect all packages that need resolution
        Set<String> allPackageKeys = new HashSet<>();
        collectAllPackages(rootDependencies, allPackageKeys);

        // Create variables for each package
        for (String pkgKey : allPackageKeys) {
            AipPackage pkg = packages.get(pkgKey);
            if (pkg == null || pkg.getAvailableVersions().isEmpty()) {
                return ResolutionResult.failure(
                    "Package " + pkgKey + " not found or has no available versions");
            }

            List<Version> versions = pkg.getAvailableVersions();
            packageVersionLists.put(pkgKey, versions);

            // Create integer variable: index into version list
            // -1 means "not selected" (for optional dependencies)
            IntVar var = model.intVar(pkgKey, -1, versions.size() - 1);
            packageVars.put(pkgKey, var);
        }

        // Add constraints for root dependencies
        for (Dependency dep : rootDependencies) {
            String pkgKey = dep.getPackage().getFullName();
            IntVar var = packageVars.get(pkgKey);
            List<Version> versions = packageVersionLists.get(pkgKey);

            // Root dependencies must be selected (not -1)
            model.arithm(var, ">=", 0).post();

            // Add version constraint
            addVersionConstraint(model, var, dep.getVersionConstraint(), versions, pkgKey, explanations);

            // Add transitive dependency constraints
            addTransitiveConstraints(model, packageVars, packageVersionLists, dep, explanations);
        }

        // Solve the model
        Solution solution = model.getSolver().findSolution();

        if (solution != null) {
            Map<String, Version> resolvedVersions = new HashMap<>();

            for (Map.Entry<String, IntVar> entry : packageVars.entrySet()) {
                String pkgKey = entry.getKey();
                int versionIndex = solution.getIntVal(entry.getValue());

                if (versionIndex >= 0) {
                    Version selectedVersion = packageVersionLists.get(pkgKey).get(versionIndex);
                    resolvedVersions.put(pkgKey, selectedVersion);
                }
            }

            return ResolutionResult.success(resolvedVersions, explanations);
        } else {
            return ResolutionResult.failure("No solution found - dependency constraints are unsatisfiable");
        }
    }

    /**
     * Collect all package keys from dependency tree
     */
    private void collectAllPackages(List<Dependency> dependencies, Set<String> packageKeys) {
        for (Dependency dep : dependencies) {
            String pkgKey = dep.getPackage().getFullName();
            if (packageKeys.add(pkgKey)) {
                // Only recurse if this is a new package
                collectAllPackages(dep.getTransitiveDependencies(), packageKeys);
            }
        }
    }

    /**
     * Add version constraint for a package
     */
    private void addVersionConstraint(Model model, IntVar var,
                                      VersionConstraint constraint,
                                      List<Version> versions,
                                      String pkgKey,
                                      Map<String, String> explanations) {

        List<Integer> validIndices = new ArrayList<>();

        for (int i = 0; i < versions.size(); i++) {
            if (constraint.satisfies(versions.get(i))) {
                validIndices.add(i);
            }
        }

        if (validIndices.isEmpty()) {
            // No valid versions - this will make the problem unsolvable
            model.arithm(var, "=", -2).post(); // Impossible constraint
            explanations.put(pkgKey, "No versions satisfy constraint: " + constraint);
        } else {
            // Restrict to valid version indices
            int[] validArray = validIndices.stream().mapToInt(Integer::intValue).toArray();
            model.member(var, validArray).post();

            String explanation = String.format("Constraint %s allows versions: %s",
                constraint,
                validIndices.stream()
                    .map(versions::get)
                    .map(Version::toString)
                    .reduce((a, b) -> a + ", " + b)
                    .orElse("none"));
            explanations.put(pkgKey, explanation);
        }
    }

    /**
     * Add constraints for transitive dependencies
     */
    private void addTransitiveConstraints(Model model,
                                          Map<String, IntVar> packageVars,
                                          Map<String, List<Version>> packageVersionLists,
                                          Dependency dependency,
                                          Map<String, String> explanations) {

        for (Dependency transDep : dependency.getTransitiveDependencies()) {
            String transKey = transDep.getPackage().getFullName();
            IntVar transVar = packageVars.get(transKey);
            List<Version> transVersions = packageVersionLists.get(transKey);

            if (transDep.isOptional()) {
                // Optional dependencies can be -1 (not selected)
                // But if selected, must satisfy version constraint
                // This is a simplified approach - just allow any valid version
                addVersionConstraint(model, transVar, transDep.getVersionConstraint(),
                    transVersions, transKey, explanations);
            } else {
                // Required transitive dependency
                model.arithm(transVar, ">=", 0).post();
                addVersionConstraint(model, transVar, transDep.getVersionConstraint(),
                    transVersions, transKey, explanations);
            }

            // Recursively add constraints for deeper transitive dependencies
            addTransitiveConstraints(model, packageVars, packageVersionLists, transDep, explanations);
        }
    }
}

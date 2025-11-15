package com.aip.packagemanager.resolver;

import com.aip.packagemanager.model.*;
import com.aip.packagemanager.solver.ChocoConstraintSolver;

import java.util.*;

/**
 * Main dependency resolver that handles transitive dependencies and conflicts
 */
public class DependencyResolver {
    private final ChocoConstraintSolver solver;

    public DependencyResolver() {
        this.solver = new ChocoConstraintSolver();
    }

    /**
     * Resolve all dependencies
     */
    public ResolutionResult resolve(Map<String, AipPackage> packages,
                                     List<Dependency> rootDependencies) {

        // Use Choco solver to find a valid solution
        ResolutionResult result = solver.solve(packages, rootDependencies);

        if (result.isSuccess()) {
            // Enhance explanations with conflict resolution information
            Map<String, String> enhancedExplanations = enhanceExplanations(
                rootDependencies,
                result.getResolvedVersions(),
                result.getResolutionExplanations()
            );

            return ResolutionResult.success(result.getResolvedVersions(), enhancedExplanations);
        }

        return result;
    }

    /**
     * Enhance explanations with conflict information
     */
    private Map<String, String> enhanceExplanations(List<Dependency> rootDependencies,
                                                     Map<String, Version> resolvedVersions,
                                                     Map<String, String> baseExplanations) {

        Map<String, String> enhanced = new HashMap<>(baseExplanations);
        Map<String, List<VersionConstraint>> allConstraints = new HashMap<>();

        // Collect all constraints for each package
        collectConstraints(rootDependencies, allConstraints, new HashSet<>());

        // Check for conflicts
        for (Map.Entry<String, List<VersionConstraint>> entry : allConstraints.entrySet()) {
            String pkgKey = entry.getKey();
            List<VersionConstraint> constraints = entry.getValue();

            if (constraints.size() > 1) {
                // Multiple constraints - potential conflict
                Version resolved = resolvedVersions.get(pkgKey);
                StringBuilder explanation = new StringBuilder();

                explanation.append("Resolved conflict for ").append(pkgKey).append(":\n");
                for (VersionConstraint constraint : constraints) {
                    explanation.append("  - Constraint: ").append(constraint);
                    if (resolved != null && constraint.satisfies(resolved)) {
                        explanation.append(" ✓ satisfied by ").append(resolved);
                    }
                    explanation.append("\n");
                }
                explanation.append("  Selected version: ").append(resolved);

                enhanced.put(pkgKey + "_conflict", explanation.toString());
            }
        }

        return enhanced;
    }

    /**
     * Collect all version constraints for each package
     */
    private void collectConstraints(List<Dependency> dependencies,
                                     Map<String, List<VersionConstraint>> allConstraints,
                                     Set<String> visited) {

        for (Dependency dep : dependencies) {
            String pkgKey = dep.getPackage().getFullName();

            allConstraints.computeIfAbsent(pkgKey, k -> new ArrayList<>())
                .add(dep.getVersionConstraint());

            if (visited.add(pkgKey)) {
                // Recurse into transitive dependencies
                collectConstraints(dep.getTransitiveDependencies(), allConstraints, visited);
            }
        }
    }
}

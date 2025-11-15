package com.aip.packagemanager.solver;

import com.aip.packagemanager.model.*;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for ChocoConstraintSolver
 */
public class ChocoConstraintSolverTest {

    @Test
    public void testSimpleSolve() {
        ChocoConstraintSolver solver = new ChocoConstraintSolver();

        // Create package with versions
        AipPackage pkg = new AipPackage("com.example", "lib-a");
        pkg.addVersion(new Version("1.0.0"));
        pkg.addVersion(new Version("1.5.0"));
        pkg.addVersion(new Version("2.0.0"));

        Map<String, AipPackage> packages = new HashMap<>();
        packages.put("com.example:lib-a", pkg);

        // Create dependency with constraint
        VersionConstraint constraint = new VersionConstraint("[1.0.0,2.0.0)");
        Dependency dep = new Dependency(pkg, constraint);

        List<Dependency> dependencies = Collections.singletonList(dep);

        // Solve
        ResolutionResult result = solver.solve(packages, dependencies);

        assertTrue(result.isSuccess());
        assertNotNull(result.getResolvedVersions().get("com.example:lib-a"));

        Version resolved = result.getResolvedVersions().get("com.example:lib-a");
        // Should be either 1.0.0 or 1.5.0 (not 2.0.0 as it's excluded)
        assertTrue(resolved.compareTo(new Version("2.0.0")) < 0);
    }

    @Test
    public void testConflictResolution() {
        ChocoConstraintSolver solver = new ChocoConstraintSolver();

        // Create common package
        AipPackage common = new AipPackage("org.example", "common");
        common.addVersion(new Version("1.0.0"));
        common.addVersion(new Version("1.5.0"));
        common.addVersion(new Version("2.0.0"));

        AipPackage moduleA = new AipPackage("org.example", "module-a");
        moduleA.addVersion(new Version("1.0.0"));

        AipPackage moduleB = new AipPackage("org.example", "module-b");
        moduleB.addVersion(new Version("1.0.0"));

        Map<String, AipPackage> packages = new HashMap<>();
        packages.put("org.example:common", common);
        packages.put("org.example:module-a", moduleA);
        packages.put("org.example:module-b", moduleB);

        // Module A depends on common [1.0.0,2.0.0)
        Dependency depCommonA = new Dependency(common, new VersionConstraint("[1.0.0,2.0.0)"));
        Dependency depA = new Dependency(moduleA, new VersionConstraint("1.0.0"));
        depA.addTransitiveDependency(depCommonA);

        // Module B depends on common [1.5.0,)
        Dependency depCommonB = new Dependency(common, new VersionConstraint("[1.5.0,)"));
        Dependency depB = new Dependency(moduleB, new VersionConstraint("1.0.0"));
        depB.addTransitiveDependency(depCommonB);

        List<Dependency> dependencies = Arrays.asList(depA, depB);

        // Solve - should choose 1.5.0 as it satisfies both constraints
        ResolutionResult result = solver.solve(packages, dependencies);

        assertTrue(result.isSuccess());
        assertEquals(new Version("1.5.0"), result.getResolvedVersions().get("org.example:common"));
    }

    @Test
    public void testUnsolvableConstraints() {
        ChocoConstraintSolver solver = new ChocoConstraintSolver();

        AipPackage pkg = new AipPackage("com.test", "lib");
        pkg.addVersion(new Version("1.0.0"));
        pkg.addVersion(new Version("2.0.0"));

        Map<String, AipPackage> packages = new HashMap<>();
        packages.put("com.test:lib", pkg);

        // Constraint that no version can satisfy
        VersionConstraint constraint = new VersionConstraint("[3.0.0,4.0.0)");
        Dependency dep = new Dependency(pkg, constraint);

        List<Dependency> dependencies = Collections.singletonList(dep);

        ResolutionResult result = solver.solve(packages, dependencies);

        assertFalse(result.isSuccess());
        assertNotNull(result.getErrorMessage());
    }

    @Test
    public void testExactVersionConstraint() {
        ChocoConstraintSolver solver = new ChocoConstraintSolver();

        AipPackage pkg = new AipPackage("com.example", "exact-lib");
        pkg.addVersion(new Version("1.0.0"));
        pkg.addVersion(new Version("1.5.0"));
        pkg.addVersion(new Version("2.0.0"));

        Map<String, AipPackage> packages = new HashMap<>();
        packages.put("com.example:exact-lib", pkg);

        VersionConstraint constraint = new VersionConstraint("1.5.0");
        Dependency dep = new Dependency(pkg, constraint);

        List<Dependency> dependencies = Collections.singletonList(dep);

        ResolutionResult result = solver.solve(packages, dependencies);

        assertTrue(result.isSuccess());
        assertEquals(new Version("1.5.0"),
            result.getResolvedVersions().get("com.example:exact-lib"));
    }

    @Test
    public void testMissingPackage() {
        ChocoConstraintSolver solver = new ChocoConstraintSolver();

        AipPackage pkg = new AipPackage("com.example", "missing");
        pkg.addVersion(new Version("1.0.0"));

        Map<String, AipPackage> packages = new HashMap<>();
        // Don't add the package to the map

        VersionConstraint constraint = new VersionConstraint("1.0.0");
        Dependency dep = new Dependency(pkg, constraint);

        List<Dependency> dependencies = Collections.singletonList(dep);

        ResolutionResult result = solver.solve(packages, dependencies);

        assertFalse(result.isSuccess());
        assertTrue(result.getErrorMessage().contains("not found"));
    }
}

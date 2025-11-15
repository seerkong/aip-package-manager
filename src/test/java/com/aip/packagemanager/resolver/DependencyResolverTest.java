package com.aip.packagemanager.resolver;

import com.aip.packagemanager.model.*;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests for DependencyResolver
 */
public class DependencyResolverTest {

    @Test
    public void testSimpleResolution() {
        DependencyResolver resolver = new DependencyResolver();

        AipPackage pkg = new AipPackage("com.example", "simple-lib");
        pkg.addVersion(new Version("1.0.0"));
        pkg.addVersion(new Version("2.0.0"));

        Map<String, AipPackage> packages = new HashMap<>();
        packages.put("com.example:simple-lib", pkg);

        Dependency dep = new Dependency(pkg, new VersionConstraint("[1.0.0,2.0.0)"));
        List<Dependency> dependencies = Collections.singletonList(dep);

        ResolutionResult result = resolver.resolve(packages, dependencies);

        assertTrue(result.isSuccess());
        assertNotNull(result.getResolvedVersions().get("com.example:simple-lib"));
    }

    @Test
    public void testTransitiveDependencyResolution() {
        DependencyResolver resolver = new DependencyResolver();

        // Create packages
        AipPackage pkgA = new AipPackage("com.example", "lib-a");
        pkgA.addVersion(new Version("1.0.0"));

        AipPackage pkgB = new AipPackage("com.example", "lib-b");
        pkgB.addVersion(new Version("1.0.0"));
        pkgB.addVersion(new Version("2.0.0"));

        Map<String, AipPackage> packages = new HashMap<>();
        packages.put("com.example:lib-a", pkgA);
        packages.put("com.example:lib-b", pkgB);

        // lib-a depends on lib-b
        Dependency depB = new Dependency(pkgB, new VersionConstraint("[1.0.0,)"));
        Dependency depA = new Dependency(pkgA, new VersionConstraint("1.0.0"));
        depA.addTransitiveDependency(depB);

        List<Dependency> dependencies = Collections.singletonList(depA);

        ResolutionResult result = resolver.resolve(packages, dependencies);

        assertTrue(result.isSuccess());
        assertEquals(2, result.getResolvedVersions().size());
        assertNotNull(result.getResolvedVersions().get("com.example:lib-a"));
        assertNotNull(result.getResolvedVersions().get("com.example:lib-b"));
    }

    @Test
    public void testConflictDetectionAndResolution() {
        DependencyResolver resolver = new DependencyResolver();

        AipPackage common = new AipPackage("org.test", "common");
        common.addVersion(new Version("1.0.0"));
        common.addVersion(new Version("1.5.0"));
        common.addVersion(new Version("2.0.0"));
        common.addVersion(new Version("2.5.0"));

        AipPackage moduleA = new AipPackage("org.test", "module-a");
        moduleA.addVersion(new Version("1.0.0"));

        AipPackage moduleB = new AipPackage("org.test", "module-b");
        moduleB.addVersion(new Version("1.0.0"));

        Map<String, AipPackage> packages = new HashMap<>();
        packages.put("org.test:common", common);
        packages.put("org.test:module-a", moduleA);
        packages.put("org.test:module-b", moduleB);

        // Create conflicting dependencies
        Dependency depCommonA = new Dependency(common, new VersionConstraint("[1.0.0,2.0.0)"));
        Dependency depA = new Dependency(moduleA, new VersionConstraint("1.0.0"));
        depA.addTransitiveDependency(depCommonA);

        Dependency depCommonB = new Dependency(common, new VersionConstraint("[1.5.0,)"));
        Dependency depB = new Dependency(moduleB, new VersionConstraint("1.0.0"));
        depB.addTransitiveDependency(depCommonB);

        List<Dependency> dependencies = Arrays.asList(depA, depB);

        ResolutionResult result = resolver.resolve(packages, dependencies);

        assertTrue(result.isSuccess());

        // Check that a version satisfying both constraints was chosen
        Version resolvedCommon = result.getResolvedVersions().get("org.test:common");
        assertNotNull(resolvedCommon);
        assertTrue(resolvedCommon.compareTo(new Version("1.5.0")) >= 0);
        assertTrue(resolvedCommon.compareTo(new Version("2.0.0")) < 0);

        // Check explanations contain conflict information
        Map<String, String> explanations = result.getResolutionExplanations();
        assertNotNull(explanations);
        assertFalse(explanations.isEmpty());
    }

    @Test
    public void testUnsolvableConflict() {
        DependencyResolver resolver = new DependencyResolver();

        AipPackage common = new AipPackage("org.test", "common");
        common.addVersion(new Version("1.0.0"));
        common.addVersion(new Version("2.0.0"));

        AipPackage moduleA = new AipPackage("org.test", "module-a");
        moduleA.addVersion(new Version("1.0.0"));

        AipPackage moduleB = new AipPackage("org.test", "module-b");
        moduleB.addVersion(new Version("1.0.0"));

        Map<String, AipPackage> packages = new HashMap<>();
        packages.put("org.test:common", common);
        packages.put("org.test:module-a", moduleA);
        packages.put("org.test:module-b", moduleB);

        // Create unsolvable conflict
        Dependency depCommonA = new Dependency(common, new VersionConstraint("[1.0.0,1.5.0)"));
        Dependency depA = new Dependency(moduleA, new VersionConstraint("1.0.0"));
        depA.addTransitiveDependency(depCommonA);

        Dependency depCommonB = new Dependency(common, new VersionConstraint("[2.0.0,)"));
        Dependency depB = new Dependency(moduleB, new VersionConstraint("1.0.0"));
        depB.addTransitiveDependency(depCommonB);

        List<Dependency> dependencies = Arrays.asList(depA, depB);

        ResolutionResult result = resolver.resolve(packages, dependencies);

        assertFalse(result.isSuccess());
        assertNotNull(result.getErrorMessage());
    }

    @Test
    public void testMultipleRootDependencies() {
        DependencyResolver resolver = new DependencyResolver();

        AipPackage pkg1 = new AipPackage("com.test", "pkg1");
        pkg1.addVersion(new Version("1.0.0"));

        AipPackage pkg2 = new AipPackage("com.test", "pkg2");
        pkg2.addVersion(new Version("2.0.0"));

        AipPackage pkg3 = new AipPackage("com.test", "pkg3");
        pkg3.addVersion(new Version("3.0.0"));

        Map<String, AipPackage> packages = new HashMap<>();
        packages.put("com.test:pkg1", pkg1);
        packages.put("com.test:pkg2", pkg2);
        packages.put("com.test:pkg3", pkg3);

        List<Dependency> dependencies = Arrays.asList(
            new Dependency(pkg1, new VersionConstraint("1.0.0")),
            new Dependency(pkg2, new VersionConstraint("2.0.0")),
            new Dependency(pkg3, new VersionConstraint("3.0.0"))
        );

        ResolutionResult result = resolver.resolve(packages, dependencies);

        assertTrue(result.isSuccess());
        assertEquals(3, result.getResolvedVersions().size());
    }
}

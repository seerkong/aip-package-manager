package com.aip.packagemanager.model;

import org.junit.jupiter.api.Test;
import java.util.Arrays;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for AipPackage class
 */
public class AipPackageTest {

    @Test
    public void testPackageCreation() {
        AipPackage pkg = new AipPackage("com.example", "my-lib");

        assertEquals("com.example", pkg.getGroupId());
        assertEquals("my-lib", pkg.getArtifactId());
        assertEquals("com.example:my-lib", pkg.getFullName());
        assertTrue(pkg.getAvailableVersions().isEmpty());
    }

    @Test
    public void testPackageWithVersions() {
        List<Version> versions = Arrays.asList(
            new Version("1.0.0"),
            new Version("1.1.0"),
            new Version("2.0.0")
        );

        AipPackage pkg = new AipPackage("com.example", "my-lib", versions);

        assertEquals(3, pkg.getAvailableVersions().size());
        assertTrue(pkg.getAvailableVersions().contains(new Version("1.0.0")));
    }

    @Test
    public void testAddVersion() {
        AipPackage pkg = new AipPackage("com.example", "my-lib");

        pkg.addVersion(new Version("1.0.0"));
        assertEquals(1, pkg.getAvailableVersions().size());

        // Adding same version should not duplicate
        pkg.addVersion(new Version("1.0.0"));
        assertEquals(1, pkg.getAvailableVersions().size());

        pkg.addVersion(new Version("2.0.0"));
        assertEquals(2, pkg.getAvailableVersions().size());
    }

    @Test
    public void testPackageEquality() {
        AipPackage pkg1 = new AipPackage("com.example", "my-lib");
        AipPackage pkg2 = new AipPackage("com.example", "my-lib");
        AipPackage pkg3 = new AipPackage("com.example", "other-lib");

        assertEquals(pkg1, pkg2);
        assertNotEquals(pkg1, pkg3);
        assertEquals(pkg1.hashCode(), pkg2.hashCode());
    }

    @Test
    public void testToString() {
        AipPackage pkg = new AipPackage("org.apache", "commons-lang3");
        assertEquals("org.apache:commons-lang3", pkg.toString());
    }
}

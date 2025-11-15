package com.aip.packagemanager.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for Version class
 */
public class VersionTest {

    @Test
    public void testVersionParsing() {
        Version v1 = new Version("1.2.3");
        assertEquals(1, v1.getMajor());
        assertEquals(2, v1.getMinor());
        assertEquals(3, v1.getPatch());
        assertEquals("1.2.3", v1.toString());
    }

    @Test
    public void testVersionComparison() {
        Version v1 = new Version("1.0.0");
        Version v2 = new Version("1.0.1");
        Version v3 = new Version("1.1.0");
        Version v4 = new Version("2.0.0");

        assertTrue(v1.compareTo(v2) < 0);
        assertTrue(v2.compareTo(v1) > 0);
        assertTrue(v1.compareTo(v3) < 0);
        assertTrue(v1.compareTo(v4) < 0);
        assertTrue(v4.compareTo(v1) > 0);
    }

    @Test
    public void testVersionEquality() {
        Version v1 = new Version("1.2.3");
        Version v2 = new Version("1.2.3");
        Version v3 = new Version("1.2.4");

        assertEquals(v1, v2);
        assertNotEquals(v1, v3);
        assertEquals(v1.hashCode(), v2.hashCode());
    }

    @Test
    public void testMajorVersionComparison() {
        Version v1 = new Version("1.9.9");
        Version v2 = new Version("2.0.0");

        assertTrue(v1.compareTo(v2) < 0);
    }

    @Test
    public void testMinorVersionComparison() {
        Version v1 = new Version("1.1.9");
        Version v2 = new Version("1.2.0");

        assertTrue(v1.compareTo(v2) < 0);
    }

    @Test
    public void testPatchVersionComparison() {
        Version v1 = new Version("1.1.1");
        Version v2 = new Version("1.1.2");

        assertTrue(v1.compareTo(v2) < 0);
    }

    @Test
    public void testVersionWithSnapshot() {
        Version v = new Version("1.2.3-SNAPSHOT");
        assertEquals(1, v.getMajor());
        assertEquals(2, v.getMinor());
        assertEquals(3, v.getPatch());
    }

    @Test
    public void testPartialVersion() {
        Version v1 = new Version("1.2");
        assertEquals(1, v1.getMajor());
        assertEquals(2, v1.getMinor());
        assertEquals(0, v1.getPatch());

        Version v2 = new Version("3");
        assertEquals(3, v2.getMajor());
        assertEquals(0, v2.getMinor());
        assertEquals(0, v2.getPatch());
    }
}

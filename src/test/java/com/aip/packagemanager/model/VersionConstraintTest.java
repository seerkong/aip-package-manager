package com.aip.packagemanager.model;

import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for VersionConstraint class
 */
public class VersionConstraintTest {

    @Test
    public void testExactVersionConstraint() {
        VersionConstraint constraint = new VersionConstraint("1.2.3");

        assertEquals(VersionConstraint.ConstraintType.EXACT, constraint.getType());
        assertEquals(new Version("1.2.3"), constraint.getExactVersion());

        assertTrue(constraint.satisfies(new Version("1.2.3")));
        assertFalse(constraint.satisfies(new Version("1.2.4")));
        assertFalse(constraint.satisfies(new Version("1.2.2")));
    }

    @Test
    public void testRangeConstraintInclusiveToExclusive() {
        VersionConstraint constraint = new VersionConstraint("[1.0,2.0)");

        assertEquals(VersionConstraint.ConstraintType.RANGE, constraint.getType());
        assertTrue(constraint.isMinInclusive());
        assertFalse(constraint.isMaxInclusive());

        assertTrue(constraint.satisfies(new Version("1.0.0")));  // inclusive
        assertTrue(constraint.satisfies(new Version("1.5.0")));
        assertTrue(constraint.satisfies(new Version("1.9.9")));
        assertFalse(constraint.satisfies(new Version("2.0.0"))); // exclusive
        assertFalse(constraint.satisfies(new Version("0.9.9")));
    }

    @Test
    public void testRangeConstraintBothInclusive() {
        VersionConstraint constraint = new VersionConstraint("[1.0,2.0]");

        assertTrue(constraint.isMinInclusive());
        assertTrue(constraint.isMaxInclusive());

        assertTrue(constraint.satisfies(new Version("1.0.0")));
        assertTrue(constraint.satisfies(new Version("2.0.0")));
        assertFalse(constraint.satisfies(new Version("2.0.1")));
    }

    @Test
    public void testRangeConstraintBothExclusive() {
        VersionConstraint constraint = new VersionConstraint("(1.0,2.0)");

        assertFalse(constraint.isMinInclusive());
        assertFalse(constraint.isMaxInclusive());

        assertFalse(constraint.satisfies(new Version("1.0.0")));
        assertTrue(constraint.satisfies(new Version("1.0.1")));
        assertTrue(constraint.satisfies(new Version("1.9.9")));
        assertFalse(constraint.satisfies(new Version("2.0.0")));
    }

    @Test
    public void testOpenEndedRangeMinOnly() {
        VersionConstraint constraint = new VersionConstraint("[1.5,)");

        assertTrue(constraint.satisfies(new Version("1.5.0")));
        assertTrue(constraint.satisfies(new Version("2.0.0")));
        assertTrue(constraint.satisfies(new Version("10.0.0")));
        assertFalse(constraint.satisfies(new Version("1.4.9")));
    }

    @Test
    public void testOpenEndedRangeMaxOnly() {
        VersionConstraint constraint = new VersionConstraint("(,2.0)");

        assertTrue(constraint.satisfies(new Version("1.9.9")));
        assertTrue(constraint.satisfies(new Version("1.0.0")));
        assertTrue(constraint.satisfies(new Version("0.0.1")));
        assertFalse(constraint.satisfies(new Version("2.0.0")));
    }

    @Test
    public void testFilterVersions() {
        VersionConstraint constraint = new VersionConstraint("[1.5,2.5)");

        List<Version> available = List.of(
            new Version("1.0.0"),
            new Version("1.5.0"),
            new Version("2.0.0"),
            new Version("2.5.0"),
            new Version("3.0.0")
        );

        List<Version> filtered = constraint.filterVersions(available);

        assertEquals(2, filtered.size());
        assertTrue(filtered.contains(new Version("1.5.0")));
        assertTrue(filtered.contains(new Version("2.0.0")));
        assertFalse(filtered.contains(new Version("1.0.0")));
        assertFalse(filtered.contains(new Version("2.5.0")));
        assertFalse(filtered.contains(new Version("3.0.0")));
    }

    @Test
    public void testToString() {
        assertEquals("1.2.3", new VersionConstraint("1.2.3").toString());
        assertEquals("[1.0,2.0)", new VersionConstraint("[1.0,2.0)").toString());
    }
}

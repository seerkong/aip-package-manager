package com.aip.packagemanager.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a version constraint in aip format
 * Examples:
 * - "1.0.0" - exact version
 * - "[1.0,2.0)" - version range (inclusive 1.0, exclusive 2.0)
 * - "[1.0,)" - version 1.0 or higher
 * - "(,2.0)" - any version below 2.0
 */
public class VersionConstraint {
    private final String original;
    private final ConstraintType type;
    private final Version exactVersion;
    private final Version minVersion;
    private final Version maxVersion;
    private final boolean minInclusive;
    private final boolean maxInclusive;

    public enum ConstraintType {
        EXACT,      // 1.0.0
        RANGE       // [1.0,2.0)
    }

    public VersionConstraint(String constraintStr) {
        this.original = constraintStr.trim();

        if (isRangeConstraint(original)) {
            this.type = ConstraintType.RANGE;
            this.exactVersion = null;

            // Parse range: [1.0,2.0) or (1.0,2.0]
            this.minInclusive = original.startsWith("[");
            this.maxInclusive = original.endsWith("]");

            String range = original.substring(1, original.length() - 1);
            String[] parts = range.split(",", 2);

            this.minVersion = parts[0].trim().isEmpty() ? null : new Version(parts[0].trim());
            this.maxVersion = parts.length > 1 && !parts[1].trim().isEmpty()
                ? new Version(parts[1].trim()) : null;
        } else {
            // Exact version
            this.type = ConstraintType.EXACT;
            this.exactVersion = new Version(original);
            this.minVersion = null;
            this.maxVersion = null;
            this.minInclusive = false;
            this.maxInclusive = false;
        }
    }

    private boolean isRangeConstraint(String str) {
        return (str.startsWith("[") || str.startsWith("("))
            && (str.endsWith("]") || str.endsWith(")"));
    }

    public boolean satisfies(Version version) {
        if (type == ConstraintType.EXACT) {
            return exactVersion.equals(version);
        }

        // Range constraint
        if (minVersion != null) {
            int minCompare = version.compareTo(minVersion);
            if (minInclusive) {
                if (minCompare < 0) return false;
            } else {
                if (minCompare <= 0) return false;
            }
        }

        if (maxVersion != null) {
            int maxCompare = version.compareTo(maxVersion);
            if (maxInclusive) {
                if (maxCompare > 0) return false;
            } else {
                if (maxCompare >= 0) return false;
            }
        }

        return true;
    }

    public List<Version> filterVersions(List<Version> versions) {
        List<Version> result = new ArrayList<>();
        for (Version v : versions) {
            if (satisfies(v)) {
                result.add(v);
            }
        }
        return result;
    }

    public ConstraintType getType() {
        return type;
    }

    public Version getExactVersion() {
        return exactVersion;
    }

    public Version getMinVersion() {
        return minVersion;
    }

    public Version getMaxVersion() {
        return maxVersion;
    }

    public boolean isMinInclusive() {
        return minInclusive;
    }

    public boolean isMaxInclusive() {
        return maxInclusive;
    }

    @Override
    public String toString() {
        return original;
    }
}

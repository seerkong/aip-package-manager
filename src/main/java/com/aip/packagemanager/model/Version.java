package com.aip.packagemanager.model;

import java.util.Objects;

/**
 * Represents a semantic version (e.g., 1.2.3)
 */
public class Version implements Comparable<Version> {
    private final int major;
    private final int minor;
    private final int patch;
    private final String original;

    public Version(String versionStr) {
        this.original = versionStr;
        String[] parts = versionStr.split("\\.");

        this.major = parts.length > 0 ? parseVersionPart(parts[0]) : 0;
        this.minor = parts.length > 1 ? parseVersionPart(parts[1]) : 0;
        this.patch = parts.length > 2 ? parseVersionPart(parts[2]) : 0;
    }

    public Version(int major, int minor, int patch) {
        this.major = major;
        this.minor = minor;
        this.patch = patch;
        this.original = major + "." + minor + "." + patch;
    }

    private int parseVersionPart(String part) {
        try {
            // Remove any non-numeric suffix (e.g., 1.0.0-SNAPSHOT -> 1.0.0)
            String numericPart = part.replaceAll("[^0-9].*", "");
            return numericPart.isEmpty() ? 0 : Integer.parseInt(numericPart);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    public int getMajor() {
        return major;
    }

    public int getMinor() {
        return minor;
    }

    public int getPatch() {
        return patch;
    }

    public String getOriginal() {
        return original;
    }

    @Override
    public int compareTo(Version other) {
        if (this.major != other.major) {
            return Integer.compare(this.major, other.major);
        }
        if (this.minor != other.minor) {
            return Integer.compare(this.minor, other.minor);
        }
        return Integer.compare(this.patch, other.patch);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Version version = (Version) o;
        return major == version.major && minor == version.minor && patch == version.patch;
    }

    @Override
    public int hashCode() {
        return Objects.hash(major, minor, patch);
    }

    @Override
    public String toString() {
        return original;
    }
}

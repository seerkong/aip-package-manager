package com.aip.packagemanager.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Represents a package with its available versions
 */
public class AipPackage {
    private final String groupId;
    private final String artifactId;
    private final List<Version> availableVersions;

    public AipPackage(String groupId, String artifactId) {
        this.groupId = groupId;
        this.artifactId = artifactId;
        this.availableVersions = new ArrayList<>();
    }

    public AipPackage(String groupId, String artifactId, List<Version> versions) {
        this.groupId = groupId;
        this.artifactId = artifactId;
        this.availableVersions = new ArrayList<>(versions);
    }

    public void addVersion(Version version) {
        if (!availableVersions.contains(version)) {
            availableVersions.add(version);
        }
    }

    public String getGroupId() {
        return groupId;
    }

    public String getArtifactId() {
        return artifactId;
    }

    public List<Version> getAvailableVersions() {
        return new ArrayList<>(availableVersions);
    }

    public String getFullName() {
        return groupId + ":" + artifactId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        AipPackage pkg = (AipPackage) o;
        return Objects.equals(groupId, pkg.groupId) &&
               Objects.equals(artifactId, pkg.artifactId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(groupId, artifactId);
    }

    @Override
    public String toString() {
        return getFullName();
    }
}

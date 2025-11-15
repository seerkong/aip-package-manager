package com.aip.packagemanager.parser;

import java.util.ArrayList;
import java.util.List;

/**
 * POJO for JSON configuration file
 */
public class DependencyConfig {
    private List<PackageDefinition> packages;
    private List<DependencyDefinition> dependencies;

    public DependencyConfig() {
        this.packages = new ArrayList<>();
        this.dependencies = new ArrayList<>();
    }

    public List<PackageDefinition> getPackages() {
        return packages;
    }

    public void setPackages(List<PackageDefinition> packages) {
        this.packages = packages;
    }

    public List<DependencyDefinition> getDependencies() {
        return dependencies;
    }

    public void setDependencies(List<DependencyDefinition> dependencies) {
        this.dependencies = dependencies;
    }

    public static class PackageDefinition {
        private String groupId;
        private String artifactId;
        private List<String> availableVersions;

        public PackageDefinition() {
            this.availableVersions = new ArrayList<>();
        }

        public String getGroupId() {
            return groupId;
        }

        public void setGroupId(String groupId) {
            this.groupId = groupId;
        }

        public String getArtifactId() {
            return artifactId;
        }

        public void setArtifactId(String artifactId) {
            this.artifactId = artifactId;
        }

        public List<String> getAvailableVersions() {
            return availableVersions;
        }

        public void setAvailableVersions(List<String> availableVersions) {
            this.availableVersions = availableVersions;
        }
    }

    public static class DependencyDefinition {
        private String groupId;
        private String artifactId;
        private String versionConstraint;
        private boolean optional;
        private List<DependencyDefinition> dependencies;

        public DependencyDefinition() {
            this.optional = false;
            this.dependencies = new ArrayList<>();
        }

        public String getGroupId() {
            return groupId;
        }

        public void setGroupId(String groupId) {
            this.groupId = groupId;
        }

        public String getArtifactId() {
            return artifactId;
        }

        public void setArtifactId(String artifactId) {
            this.artifactId = artifactId;
        }

        public String getVersionConstraint() {
            return versionConstraint;
        }

        public void setVersionConstraint(String versionConstraint) {
            this.versionConstraint = versionConstraint;
        }

        public boolean isOptional() {
            return optional;
        }

        public void setOptional(boolean optional) {
            this.optional = optional;
        }

        public List<DependencyDefinition> getDependencies() {
            return dependencies;
        }

        public void setDependencies(List<DependencyDefinition> dependencies) {
            this.dependencies = dependencies;
        }
    }
}

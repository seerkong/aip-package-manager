package com.aip.packagemanager.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Represents a dependency with its constraints and transitive dependencies
 */
public class Dependency {
    private final AipPackage pkg;
    private final VersionConstraint versionConstraint;
    private final List<Dependency> transitiveDependencies;
    private final boolean optional;

    public Dependency(AipPackage pkg, VersionConstraint versionConstraint) {
        this(pkg, versionConstraint, false);
    }

    public Dependency(AipPackage pkg, VersionConstraint versionConstraint, boolean optional) {
        this.pkg = pkg;
        this.versionConstraint = versionConstraint;
        this.transitiveDependencies = new ArrayList<>();
        this.optional = optional;
    }

    public void addTransitiveDependency(Dependency dependency) {
        this.transitiveDependencies.add(dependency);
    }

    public AipPackage getPackage() {
        return pkg;
    }

    public VersionConstraint getVersionConstraint() {
        return versionConstraint;
    }

    public List<Dependency> getTransitiveDependencies() {
        return new ArrayList<>(transitiveDependencies);
    }

    public boolean isOptional() {
        return optional;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Dependency that = (Dependency) o;
        return Objects.equals(pkg, that.pkg);
    }

    @Override
    public int hashCode() {
        return Objects.hash(pkg);
    }

    @Override
    public String toString() {
        return pkg.getFullName() + ":" + versionConstraint;
    }
}

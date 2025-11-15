package com.aip.packagemanager.resolver;

import com.aip.packagemanager.model.Dependency;
import com.aip.packagemanager.model.Version;

import java.util.*;

/**
 * Represents a dependency tree with resolved versions
 */
public class DependencyTree {
    private final List<TreeNode> roots;

    public DependencyTree() {
        this.roots = new ArrayList<>();
    }

    public void addRoot(TreeNode node) {
        roots.add(node);
    }

    public List<TreeNode> getRoots() {
        return new ArrayList<>(roots);
    }

    /**
     * Build dependency tree from dependencies and resolved versions
     */
    public static DependencyTree build(List<Dependency> rootDependencies,
                                       Map<String, Version> resolvedVersions) {

        DependencyTree tree = new DependencyTree();
        Set<String> visited = new HashSet<>();

        for (Dependency dep : rootDependencies) {
            TreeNode node = buildNode(dep, resolvedVersions, visited, 0);
            tree.addRoot(node);
        }

        return tree;
    }

    private static TreeNode buildNode(Dependency dep,
                                      Map<String, Version> resolvedVersions,
                                      Set<String> visited,
                                      int depth) {

        String pkgKey = dep.getPackage().getFullName();
        Version resolvedVersion = resolvedVersions.get(pkgKey);

        TreeNode node = new TreeNode(
            dep.getPackage().getGroupId(),
            dep.getPackage().getArtifactId(),
            resolvedVersion,
            dep.getVersionConstraint().toString(),
            depth
        );

        // Avoid infinite recursion in circular dependencies
        if (!visited.contains(pkgKey)) {
            visited.add(pkgKey);

            for (Dependency transDep : dep.getTransitiveDependencies()) {
                TreeNode childNode = buildNode(transDep, resolvedVersions, new HashSet<>(visited), depth + 1);
                node.addChild(childNode);
            }
        }

        return node;
    }

    /**
     * Node in the dependency tree
     */
    public static class TreeNode {
        private final String groupId;
        private final String artifactId;
        private final Version resolvedVersion;
        private final String constraint;
        private final int depth;
        private final List<TreeNode> children;

        public TreeNode(String groupId, String artifactId, Version resolvedVersion,
                       String constraint, int depth) {
            this.groupId = groupId;
            this.artifactId = artifactId;
            this.resolvedVersion = resolvedVersion;
            this.constraint = constraint;
            this.depth = depth;
            this.children = new ArrayList<>();
        }

        public void addChild(TreeNode child) {
            children.add(child);
        }

        public String getGroupId() {
            return groupId;
        }

        public String getArtifactId() {
            return artifactId;
        }

        public Version getResolvedVersion() {
            return resolvedVersion;
        }

        public String getConstraint() {
            return constraint;
        }

        public int getDepth() {
            return depth;
        }

        public List<TreeNode> getChildren() {
            return new ArrayList<>(children);
        }

        public String getFullName() {
            return groupId + ":" + artifactId;
        }
    }
}

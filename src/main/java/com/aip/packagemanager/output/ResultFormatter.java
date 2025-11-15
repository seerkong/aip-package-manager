package com.aip.packagemanager.output;

import com.aip.packagemanager.model.ResolutionResult;
import com.aip.packagemanager.model.Version;
import com.aip.packagemanager.resolver.DependencyTree;

import java.util.Map;
import java.util.TreeMap;

/**
 * Formats resolution results for display
 */
public class ResultFormatter {

    /**
     * Format resolution result as human-readable text
     */
    public String format(ResolutionResult result, DependencyTree tree) {
        StringBuilder sb = new StringBuilder();

        if (!result.isSuccess()) {
            sb.append("========================================\n");
            sb.append("RESOLUTION FAILED\n");
            sb.append("========================================\n");
            sb.append("Error: ").append(result.getErrorMessage()).append("\n");
            return sb.toString();
        }

        sb.append("========================================\n");
        sb.append("DEPENDENCY RESOLUTION SUCCESSFUL\n");
        sb.append("========================================\n\n");

        // 1. Final Version List
        sb.append("1. RESOLVED VERSIONS\n");
        sb.append("----------------------------------------\n");
        Map<String, Version> sortedVersions = new TreeMap<>(result.getResolvedVersions());
        for (Map.Entry<String, Version> entry : sortedVersions.entrySet()) {
            sb.append(String.format("%-40s -> %s\n", entry.getKey(), entry.getValue()));
        }
        sb.append("\n");

        // 2. Dependency Tree
        sb.append("2. DEPENDENCY TREE\n");
        sb.append("----------------------------------------\n");
        for (DependencyTree.TreeNode root : tree.getRoots()) {
            formatTreeNode(sb, root, "");
        }
        sb.append("\n");

        // 3. Conflict Resolution Explanations
        sb.append("3. RESOLUTION EXPLANATIONS\n");
        sb.append("----------------------------------------\n");
        Map<String, String> sortedExplanations = new TreeMap<>(result.getResolutionExplanations());
        for (Map.Entry<String, String> entry : sortedExplanations.entrySet()) {
            if (entry.getKey().endsWith("_conflict")) {
                sb.append("\n").append(entry.getValue()).append("\n");
            }
        }

        // Show regular explanations
        sb.append("\nConstraint Details:\n");
        for (Map.Entry<String, String> entry : sortedExplanations.entrySet()) {
            if (!entry.getKey().endsWith("_conflict")) {
                sb.append("  ").append(entry.getKey()).append(":\n");
                sb.append("    ").append(entry.getValue()).append("\n");
            }
        }

        return sb.toString();
    }

    /**
     * Format a tree node recursively
     */
    private void formatTreeNode(StringBuilder sb, DependencyTree.TreeNode node, String prefix) {
        sb.append(prefix);

        if (!prefix.isEmpty()) {
            sb.append("+- ");
        }

        sb.append(node.getFullName());
        sb.append(":");
        sb.append(node.getResolvedVersion() != null ? node.getResolvedVersion() : "UNRESOLVED");
        sb.append(" (constraint: ").append(node.getConstraint()).append(")");
        sb.append("\n");

        String childPrefix = prefix + (prefix.isEmpty() ? "" : "   ");
        for (DependencyTree.TreeNode child : node.getChildren()) {
            formatTreeNode(sb, child, childPrefix);
        }
    }

    /**
     * Format as JSON (for machine-readable output)
     */
    public String formatAsJson(ResolutionResult result) {
        StringBuilder sb = new StringBuilder();
        sb.append("{\n");
        sb.append("  \"success\": ").append(result.isSuccess()).append(",\n");

        if (result.isSuccess()) {
            sb.append("  \"resolvedVersions\": {\n");
            Map<String, Version> versions = result.getResolvedVersions();
            int count = 0;
            for (Map.Entry<String, Version> entry : versions.entrySet()) {
                sb.append("    \"").append(entry.getKey()).append("\": \"")
                  .append(entry.getValue()).append("\"");
                if (++count < versions.size()) {
                    sb.append(",");
                }
                sb.append("\n");
            }
            sb.append("  }\n");
        } else {
            sb.append("  \"error\": \"").append(result.getErrorMessage()).append("\"\n");
        }

        sb.append("}\n");
        return sb.toString();
    }
}

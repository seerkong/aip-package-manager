package com.aip.packagemanager;

import com.aip.packagemanager.model.*;
import com.aip.packagemanager.parser.ConfigParser;
import com.aip.packagemanager.resolver.DependencyResolver;
import com.aip.packagemanager.resolver.DependencyTree;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * End-to-end integration tests
 */
public class IntegrationTest {

    @Test
    public void testSimpleConfigEndToEnd() throws IOException {
        // Parse config
        ConfigParser parser = new ConfigParser();
        ConfigParser.ParsedConfig config = parser.parse("src/test/resources/testdata/simple-config.json");

        // Resolve dependencies
        DependencyResolver resolver = new DependencyResolver();
        ResolutionResult result = resolver.resolve(config.getPackages(), config.getDependencies());

        // Verify success
        assertTrue(result.isSuccess());
        assertFalse(result.getResolvedVersions().isEmpty());

        // Build dependency tree
        DependencyTree tree = DependencyTree.build(config.getDependencies(), result.getResolvedVersions());
        assertNotNull(tree);
        assertFalse(tree.getRoots().isEmpty());
    }

    @Test
    public void testConflictConfigEndToEnd() throws IOException {
        // Parse config with conflicts
        ConfigParser parser = new ConfigParser();
        ConfigParser.ParsedConfig config = parser.parse("src/test/resources/testdata/conflict-config.json");

        // Resolve dependencies
        DependencyResolver resolver = new DependencyResolver();
        ResolutionResult result = resolver.resolve(config.getPackages(), config.getDependencies());

        // Verify success
        assertTrue(result.isSuccess());

        // Verify common package was resolved
        Version commonVersion = result.getResolvedVersions().get("org.example:common");
        assertNotNull(commonVersion);

        // Should satisfy both constraints: [1.0.0,2.0.0) and [1.5.0,)
        assertTrue(commonVersion.compareTo(new Version("1.5.0")) >= 0);
        assertTrue(commonVersion.compareTo(new Version("2.0.0")) < 0);

        // Check for conflict explanation
        Map<String, String> explanations = result.getResolutionExplanations();
        boolean hasConflictExplanation = explanations.keySet().stream()
            .anyMatch(key -> key.contains("conflict") || key.equals("org.example:common"));
        assertTrue(hasConflictExplanation);
    }

    @Test
    public void testUnsolvableConfigEndToEnd() throws IOException {
        // Parse unsolvable config
        ConfigParser parser = new ConfigParser();
        ConfigParser.ParsedConfig config = parser.parse("src/test/resources/testdata/unsolvable-config.json");

        // Attempt to resolve
        DependencyResolver resolver = new DependencyResolver();
        ResolutionResult result = resolver.resolve(config.getPackages(), config.getDependencies());

        // Verify failure
        assertFalse(result.isSuccess());
        assertNotNull(result.getErrorMessage());
        assertTrue(result.getResolvedVersions().isEmpty());
    }

    @Test
    public void testMainExampleConfig() throws IOException {
        // Test the main example config from project root
        ConfigParser parser = new ConfigParser();
        ConfigParser.ParsedConfig config = parser.parse("dependency-config.json");

        DependencyResolver resolver = new DependencyResolver();
        ResolutionResult result = resolver.resolve(config.getPackages(), config.getDependencies());

        assertTrue(result.isSuccess());

        // Verify all expected packages are resolved
        assertNotNull(result.getResolvedVersions().get("com.google.guava:guava"));
        assertNotNull(result.getResolvedVersions().get("org.slf4j:slf4j-api"));
        assertNotNull(result.getResolvedVersions().get("commons-io:commons-io"));
        assertNotNull(result.getResolvedVersions().get("org.apache.commons:commons-lang3"));
        assertNotNull(result.getResolvedVersions().get("ch.qos.logback:logback-classic"));

        // Verify slf4j conflict was resolved (appears in two places with different constraints)
        Version slf4jVersion = result.getResolvedVersions().get("org.slf4j:slf4j-api");
        assertTrue(slf4jVersion.compareTo(new Version("1.7.30")) >= 0);
        assertTrue(slf4jVersion.compareTo(new Version("2.0.0")) < 0);
    }

    @Test
    public void testDependencyTreeConstruction() throws IOException {
        ConfigParser parser = new ConfigParser();
        ConfigParser.ParsedConfig config = parser.parse("src/test/resources/testdata/conflict-config.json");

        DependencyResolver resolver = new DependencyResolver();
        ResolutionResult result = resolver.resolve(config.getPackages(), config.getDependencies());

        assertTrue(result.isSuccess());

        // Build tree
        DependencyTree tree = DependencyTree.build(config.getDependencies(), result.getResolvedVersions());

        assertNotNull(tree);
        List<DependencyTree.TreeNode> roots = tree.getRoots();
        assertEquals(2, roots.size()); // module-a and module-b

        // Check tree structure
        for (DependencyTree.TreeNode root : roots) {
            assertNotNull(root.getResolvedVersion());
            assertEquals(0, root.getDepth());

            if (root.getArtifactId().equals("module-a") || root.getArtifactId().equals("module-b")) {
                // Both modules have transitive dependency on common
                assertEquals(1, root.getChildren().size());

                DependencyTree.TreeNode child = root.getChildren().get(0);
                assertEquals("common", child.getArtifactId());
                assertEquals(1, child.getDepth());
            }
        }
    }
}

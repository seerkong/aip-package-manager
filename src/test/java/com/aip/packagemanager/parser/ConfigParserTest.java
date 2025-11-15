package com.aip.packagemanager.parser;

import com.aip.packagemanager.model.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for ConfigParser
 */
public class ConfigParserTest {

    @Test
    public void testParseSimpleConfig() throws IOException {
        String configPath = "src/test/resources/testdata/simple-config.json";
        ConfigParser parser = new ConfigParser();

        ConfigParser.ParsedConfig config = parser.parse(configPath);

        assertNotNull(config);
        assertEquals(2, config.getPackages().size());
        assertEquals(1, config.getDependencies().size());

        // Check package
        AipPackage pkg = config.getPackages().get("com.example:lib-a");
        assertNotNull(pkg);
        assertEquals("com.example", pkg.getGroupId());
        assertEquals("lib-a", pkg.getArtifactId());
        assertEquals(3, pkg.getAvailableVersions().size());

        // Check dependency
        Dependency dep = config.getDependencies().get(0);
        assertEquals("com.example:lib-a", dep.getPackage().getFullName());
        assertFalse(dep.isOptional());
    }

    @Test
    public void testParseConfigWithConflict() throws IOException {
        String configPath = "src/test/resources/testdata/conflict-config.json";
        ConfigParser parser = new ConfigParser();

        ConfigParser.ParsedConfig config = parser.parse(configPath);

        assertEquals(3, config.getPackages().size());
        assertEquals(2, config.getDependencies().size());

        // Verify transitive dependencies
        Dependency moduleA = config.getDependencies().get(0);
        assertEquals(1, moduleA.getTransitiveDependencies().size());

        Dependency commonFromA = moduleA.getTransitiveDependencies().get(0);
        assertEquals("org.example:common", commonFromA.getPackage().getFullName());
    }

    @Test
    public void testParseInvalidFile(@TempDir Path tempDir) throws IOException {
        Path invalidFile = tempDir.resolve("invalid.json");
        try (FileWriter writer = new FileWriter(invalidFile.toFile())) {
            writer.write("{invalid json}");
        }

        ConfigParser parser = new ConfigParser();
        assertThrows(Exception.class, () -> parser.parse(invalidFile.toString()));
    }

    @Test
    public void testParseNonExistentFile() {
        ConfigParser parser = new ConfigParser();
        assertThrows(IOException.class, () -> parser.parse("non-existent-file.json"));
    }

    @Test
    public void testPackageVersionParsing() throws IOException {
        String configPath = "src/test/resources/testdata/simple-config.json";
        ConfigParser parser = new ConfigParser();

        ConfigParser.ParsedConfig config = parser.parse(configPath);
        AipPackage pkg = config.getPackages().get("com.example:lib-a");

        List<Version> versions = pkg.getAvailableVersions();
        assertTrue(versions.contains(new Version("1.0.0")));
        assertTrue(versions.contains(new Version("1.1.0")));
        assertTrue(versions.contains(new Version("2.0.0")));
    }
}

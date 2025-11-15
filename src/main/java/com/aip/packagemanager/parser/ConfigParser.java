package com.aip.packagemanager.parser;

import com.aip.packagemanager.model.*;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.FileReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Parser for JSON configuration files
 */
public class ConfigParser {
    private final Gson gson;

    public ConfigParser() {
        this.gson = new GsonBuilder()
                .setPrettyPrinting()
                .create();
    }

    /**
     * Parse a JSON configuration file
     */
    public ParsedConfig parse(String filePath) throws IOException {
        try (FileReader reader = new FileReader(filePath)) {
            DependencyConfig config = gson.fromJson(reader, DependencyConfig.class);
            return convertToModel(config);
        }
    }

    /**
     * Convert JSON config to internal model
     */
    private ParsedConfig convertToModel(DependencyConfig config) {
        Map<String, AipPackage> packageMap = new HashMap<>();

        // Parse packages with available versions
        for (DependencyConfig.PackageDefinition pkgDef : config.getPackages()) {
            String key = pkgDef.getGroupId() + ":" + pkgDef.getArtifactId();

            List<Version> versions = pkgDef.getAvailableVersions().stream()
                    .map(Version::new)
                    .collect(Collectors.toList());

            AipPackage pkg = new AipPackage(pkgDef.getGroupId(), pkgDef.getArtifactId(), versions);
            packageMap.put(key, pkg);
        }

        // Parse dependencies
        List<Dependency> dependencies = config.getDependencies().stream()
                .map(depDef -> convertDependency(depDef, packageMap))
                .collect(Collectors.toList());

        return new ParsedConfig(packageMap, dependencies);
    }

    private Dependency convertDependency(
            DependencyConfig.DependencyDefinition depDef,
            Map<String, AipPackage> packageMap) {

        String key = depDef.getGroupId() + ":" + depDef.getArtifactId();
        AipPackage pkg = packageMap.get(key);

        if (pkg == null) {
            // Create a package if not defined in packages section
            pkg = new AipPackage(depDef.getGroupId(), depDef.getArtifactId());
            packageMap.put(key, pkg);
        }

        VersionConstraint constraint = new VersionConstraint(depDef.getVersionConstraint());
        Dependency dependency = new Dependency(pkg, constraint, depDef.isOptional());

        // Parse transitive dependencies
        for (DependencyConfig.DependencyDefinition transDep : depDef.getDependencies()) {
            Dependency transitiveDep = convertDependency(transDep, packageMap);
            dependency.addTransitiveDependency(transitiveDep);
        }

        return dependency;
    }

    /**
     * Result of parsing configuration
     */
    public static class ParsedConfig {
        private final Map<String, AipPackage> packages;
        private final List<Dependency> dependencies;

        public ParsedConfig(Map<String, AipPackage> packages, List<Dependency> dependencies) {
            this.packages = packages;
            this.dependencies = dependencies;
        }

        public Map<String, AipPackage> getPackages() {
            return packages;
        }

        public List<Dependency> getDependencies() {
            return dependencies;
        }
    }
}

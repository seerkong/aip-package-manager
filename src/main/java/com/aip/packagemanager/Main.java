package com.aip.packagemanager;

import com.aip.packagemanager.model.Dependency;
import com.aip.packagemanager.model.AipPackage;
import com.aip.packagemanager.model.ResolutionResult;
import com.aip.packagemanager.output.ResultFormatter;
import com.aip.packagemanager.parser.ConfigParser;
import com.aip.packagemanager.resolver.DependencyResolver;
import com.aip.packagemanager.resolver.DependencyTree;
import org.apache.commons.cli.*;

import java.io.File;
import java.util.List;
import java.util.Map;

/**
 * Main entry point for the AIP Package Manager
 */
public class Main {

    public static void main(String[] args) {
        Options options = createOptions();
        CommandLineParser parser = new DefaultParser();
        HelpFormatter formatter = new HelpFormatter();

        try {
            CommandLine cmd = parser.parse(options, args);

            if (cmd.hasOption("h")) {
                printHelp(formatter, options);
                return;
            }

            String configFile = cmd.getOptionValue("f", "dependency-config.json");
            String outputFormat = cmd.getOptionValue("o", "text");
            boolean verbose = cmd.hasOption("v");

            // Validate config file exists
            File file = new File(configFile);
            if (!file.exists()) {
                System.err.println("Error: Configuration file not found: " + configFile);
                System.exit(1);
            }

            // Run dependency resolution
            runResolution(configFile, outputFormat, verbose);

        } catch (ParseException e) {
            System.err.println("Error parsing command line: " + e.getMessage());
            printHelp(formatter, options);
            System.exit(1);
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            if (args.length > 0 && (args[0].equals("-v") || args[0].equals("--verbose"))) {
                e.printStackTrace();
            }
            System.exit(1);
        }
    }

    private static Options createOptions() {
        Options options = new Options();

        options.addOption(Option.builder("f")
                .longOpt("file")
                .hasArg()
                .argName("FILE")
                .desc("Input configuration file (default: dependency-config.json)")
                .build());

        options.addOption(Option.builder("o")
                .longOpt("output")
                .hasArg()
                .argName("FORMAT")
                .desc("Output format: text or json (default: text)")
                .build());

        options.addOption(Option.builder("v")
                .longOpt("verbose")
                .desc("Enable verbose output")
                .build());

        options.addOption(Option.builder("h")
                .longOpt("help")
                .desc("Show this help message")
                .build());

        return options;
    }

    private static void printHelp(HelpFormatter formatter, Options options) {
        System.out.println("AIP Package Manager - Dependency Resolver");
        System.out.println("Uses Choco-solver for constraint-based dependency resolution");
        System.out.println();
        formatter.printHelp("aip-package-manager", options);
        System.out.println();
        System.out.println("Example:");
        System.out.println("  java -jar aip-package-manager.jar -f my-deps.json -o text");
    }

    private static void runResolution(String configFile, String outputFormat, boolean verbose)
            throws Exception {

        if (verbose) {
            System.out.println("Reading configuration from: " + configFile);
        }

        // Parse configuration
        ConfigParser configParser = new ConfigParser();
        ConfigParser.ParsedConfig config = configParser.parse(configFile);

        Map<String, AipPackage> packages = config.getPackages();
        List<Dependency> dependencies = config.getDependencies();

        if (verbose) {
            System.out.println("Found " + packages.size() + " packages");
            System.out.println("Found " + dependencies.size() + " root dependencies");
            System.out.println("\nResolving dependencies...\n");
        }

        // Resolve dependencies
        DependencyResolver resolver = new DependencyResolver();
        ResolutionResult result = resolver.resolve(packages, dependencies);

        // Build dependency tree
        DependencyTree tree = null;
        if (result.isSuccess()) {
            tree = DependencyTree.build(dependencies, result.getResolvedVersions());
        }

        // Format and output results
        ResultFormatter formatter = new ResultFormatter();
        String output;

        if ("json".equalsIgnoreCase(outputFormat)) {
            output = formatter.formatAsJson(result);
        } else {
            output = formatter.format(result, tree);
        }

        System.out.println(output);

        // Exit with appropriate code
        System.exit(result.isSuccess() ? 0 : 1);
    }
}

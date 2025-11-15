package com.aip.packagemanager.model;

import java.util.HashMap;
import java.util.Map;

/**
 * Result of dependency resolution
 */
public class ResolutionResult {
    private final Map<String, Version> resolvedVersions;
    private final Map<String, String> resolutionExplanations;
    private final boolean success;
    private final String errorMessage;

    private ResolutionResult(Map<String, Version> resolvedVersions,
                            Map<String, String> resolutionExplanations,
                            boolean success,
                            String errorMessage) {
        this.resolvedVersions = resolvedVersions;
        this.resolutionExplanations = resolutionExplanations;
        this.success = success;
        this.errorMessage = errorMessage;
    }

    public static ResolutionResult success(Map<String, Version> resolvedVersions,
                                          Map<String, String> explanations) {
        return new ResolutionResult(resolvedVersions, explanations, true, null);
    }

    public static ResolutionResult failure(String errorMessage) {
        return new ResolutionResult(new HashMap<>(), new HashMap<>(), false, errorMessage);
    }

    public Map<String, Version> getResolvedVersions() {
        return new HashMap<>(resolvedVersions);
    }

    public Map<String, String> getResolutionExplanations() {
        return new HashMap<>(resolutionExplanations);
    }

    public boolean isSuccess() {
        return success;
    }

    public String getErrorMessage() {
        return errorMessage;
    }
}

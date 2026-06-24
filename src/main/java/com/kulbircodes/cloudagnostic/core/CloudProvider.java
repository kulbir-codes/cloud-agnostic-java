package com.kulbircodes.cloudagnostic.core;

public enum CloudProvider {
    AWS,
    AZURE,
    LOCAL;

    public static CloudProvider fromString(String value) {
        try {
            return CloudProvider.valueOf(value.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                "Unsupported cloud provider: " + value + ". Supported: AWS, AZURE, LOCAL");
        }
    }
}

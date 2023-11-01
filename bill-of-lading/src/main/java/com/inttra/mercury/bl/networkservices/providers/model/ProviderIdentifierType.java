package com.inttra.mercury.bl.networkservices.providers.model;

/**
 * Identifier to distinguish the provider (platforms)
 */
public enum ProviderIdentifierType {
    WaveBL,
    TestProvider;

    public static ProviderIdentifierType from(String value) {
        try {
            return ProviderIdentifierType.valueOf(value);
        }
        catch (Exception ex) {
            throw new IllegalArgumentException("Invalid ProviderIdentifierType: " + value);
        }
    }
}

package com.inttra.mercury.providers.common.model;

import lombok.Getter;

public enum ProviderType {
    EBillOfLadingProvider(RequestType.Register, RequestType.Connect);

    @Getter
    private RequestType[] supportedRequestTypes;

    private ProviderType(RequestType... supportedRequestTypes) {
        this.supportedRequestTypes = supportedRequestTypes;
    }

    public static ProviderType from(String value) {
        try {
            return ProviderType.valueOf(value);
        }
        catch (Exception ex) {
            throw new IllegalArgumentException("Invalid ProviderType: " + value);
        }
    }
}

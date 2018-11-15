package com.inttra.mercury.sqs;

import lombok.Getter;

import static com.google.common.base.Preconditions.checkNotNull;

@Getter
public final class AWSConfig {
    private final String serviceEndpoint;
    private final String signingRegion;

    public AWSConfig(String serviceEndpoint, String signingRegion) {
        this.serviceEndpoint = checkNotNull(serviceEndpoint);
        this.signingRegion = checkNotNull(signingRegion);
    }
}

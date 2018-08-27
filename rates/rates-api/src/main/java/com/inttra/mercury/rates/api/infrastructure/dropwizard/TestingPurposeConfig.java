package com.inttra.mercury.rates.api.infrastructure.dropwizard;

import lombok.Data;

@Data
public class TestingPurposeConfig {
    private String clockTime;
    private boolean useIntegerIdGenerator;

    private String sqsServiceEndpoint;
    private String sqsSigningRegion;
}

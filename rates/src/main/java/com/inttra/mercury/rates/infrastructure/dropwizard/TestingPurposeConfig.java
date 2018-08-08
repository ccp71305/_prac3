package com.inttra.mercury.rates.infrastructure.dropwizard;

import lombok.Data;

@Data
public class TestingPurposeConfig {
    private String clockTime;
    private boolean useIntegerIdGenerator;

    private String sqsServiceEndpoint;
    private String sqsSigningRegion;
}

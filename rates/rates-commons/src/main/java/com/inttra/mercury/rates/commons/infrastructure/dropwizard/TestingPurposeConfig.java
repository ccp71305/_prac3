package com.inttra.mercury.rates.commons.infrastructure.dropwizard;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class TestingPurposeConfig {
    private String clockTime;
    private boolean useIntegerIdGenerator;

    private String sqsServiceEndpoint;
    private String sqsSigningRegion;

    private String s3ServiceEndpoint;
    private String s3SigningRegion;

    private boolean useDummySns;
}

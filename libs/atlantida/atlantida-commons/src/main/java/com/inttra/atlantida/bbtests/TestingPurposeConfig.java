package com.inttra.atlantida.bbtests;

import lombok.Data;

@Data
public class TestingPurposeConfig {
    private String clockTime;
    private boolean useIntegerIdGenerator;

    private String signingRegion;
    private String sqsServiceEndpoint;
    private String s3ServiceEndpoint;
    private String dynamoServiceEndpoint;

    private boolean useDummySns;
}

package com.inttra.mercury.cam.config;

import lombok.Data;

@Data
public class TestingPurposeConfig {
    /**
     * AWS services endpoint configuration in case using local stack
     */
    private String serviceEndpoint;
    private String signingRegion;

    /**
     * Freezing tests clock at particular time to keep green time-based validations.
     * Example: 2017-10-09T10:15:30.00Z
     */
    private String clockTime;

    private String clockFilePath;

    private boolean useCompactIntegerIdGenerator;
}

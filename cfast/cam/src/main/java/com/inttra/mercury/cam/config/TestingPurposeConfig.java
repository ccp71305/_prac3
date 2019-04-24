package com.inttra.mercury.cam.config;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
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

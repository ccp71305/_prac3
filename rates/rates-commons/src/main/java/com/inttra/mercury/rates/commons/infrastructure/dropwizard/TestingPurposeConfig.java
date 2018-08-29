package com.inttra.mercury.rates.commons.infrastructure.dropwizard;

import lombok.Data;

@Data
public class TestingPurposeConfig {
    private String clockTime;
    private boolean useIntegerIdGenerator;
}

package com.inttra.mercury.rates.infrastructure.dropwizard;

import lombok.Data;

@Data
class TestingPurposeConfig {
    private String clockTime;
    private boolean useIntegerIdGenerator;
}

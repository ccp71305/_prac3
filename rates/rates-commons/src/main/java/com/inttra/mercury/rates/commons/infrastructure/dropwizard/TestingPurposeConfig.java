package com.inttra.mercury.rates.commons.infrastructure.dropwizard;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class TestingPurposeConfig {
    private String clockTime;
    private boolean useIntegerIdGenerator;
}

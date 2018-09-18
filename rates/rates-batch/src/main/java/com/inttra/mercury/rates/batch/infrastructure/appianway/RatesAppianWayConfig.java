package com.inttra.mercury.rates.batch.infrastructure.appianway;

import lombok.Data;
import org.hibernate.validator.constraints.NotEmpty;

@Data
public class RatesAppianWayConfig {
    @NotEmpty
    private String componentName;

    @NotEmpty
    private String snsTopicARN;
}

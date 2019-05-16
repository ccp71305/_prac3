package com.inttra.mercury.rates.batch.infrastructure.appianway;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.NotEmpty;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RatesAppianWayConfig {
    @NotEmpty
    private String componentName;

    @NotEmpty
    private String snsTopicARN;
}

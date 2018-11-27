package com.inttra.mercury.cfast.batch.infrastructure.configs;

import lombok.Data;
import org.hibernate.validator.constraints.NotEmpty;

@Data
public class AppianWayConfig {
    @NotEmpty
    private String componentName;

    @NotEmpty
    private String snsTopicARN;
}

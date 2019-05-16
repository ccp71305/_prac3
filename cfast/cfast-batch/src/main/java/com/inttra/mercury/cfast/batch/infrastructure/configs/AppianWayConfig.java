package com.inttra.mercury.cfast.batch.infrastructure.configs;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.NotEmpty;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AppianWayConfig {
    @NotEmpty
    private String componentName;

    @NotEmpty
    private String snsTopicARN;
}

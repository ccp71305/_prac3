package com.inttra.mercury.cfast.batch.infrastructure.configs;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PodConfiguration {
    private int numberOfApplicationInstances;
}

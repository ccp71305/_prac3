package com.inttra.mercury.rates.commons.infrastructure.dropwizard;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PodConfiguration {
    private int numberOfApplicationInstances;
}

package com.inttra.mercury.rates.commons.infrastructure.dropwizard;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PodConfiguration {
    private int numberOfApplicationInstances;
}

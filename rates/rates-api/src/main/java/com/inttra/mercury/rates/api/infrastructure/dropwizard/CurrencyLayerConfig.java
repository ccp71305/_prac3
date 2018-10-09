package com.inttra.mercury.rates.api.infrastructure.dropwizard;

import lombok.Data;
import org.hibernate.validator.constraints.NotBlank;

@Data
public class CurrencyLayerConfig {
    @NotBlank
    private String accessKey;

    @NotBlank
    private String uri;
}

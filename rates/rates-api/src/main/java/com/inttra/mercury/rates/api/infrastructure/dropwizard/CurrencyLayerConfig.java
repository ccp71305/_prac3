package com.inttra.mercury.rates.api.infrastructure.dropwizard;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.NotBlank;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CurrencyLayerConfig {
    @NotBlank
    private String accessKey;

    @NotBlank
    private String uri;
}

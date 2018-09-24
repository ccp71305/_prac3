package com.inttra.mercury.rates.commons.infrastructure.dropwizard;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.NotBlank;

import javax.validation.constraints.Min;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CachingConfig {
    @NotBlank
    private String name;
    @Min(1)
    private int cacheMaxSize;
    @Min(1)
    private int invalidationTimeInSeconds;
}

package com.inttra.mercury.rates.infrastructure.dropwizard;

import com.inttra.mercury.config.ApplicationConfiguration;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.hibernate.validator.constraints.NotBlank;

@Data
@EqualsAndHashCode(callSuper = false)
public class RatesApplicationConfig extends ApplicationConfiguration {

    @NotBlank
    private String dynamoDBPrefix;

    private boolean swaggerEnabled;
}

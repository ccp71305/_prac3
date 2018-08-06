package com.inttra.mercury.rates.infrastructure.dropwizard;

import com.inttra.mercury.config.ApplicationConfiguration;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotNull;

@Data
@Builder
@EqualsAndHashCode(callSuper = false)
public class RatesApplicationConfig extends ApplicationConfiguration {

    @NotNull
    private DynamoDbOptions dynamoDbOptions;

    private TestingPurposeConfig testingPurposeConfig;

    private boolean swaggerEnabled;
}

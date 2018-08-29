package com.inttra.mercury.rates.api.infrastructure.dropwizard;

import com.inttra.mercury.config.ApplicationConfiguration;
import com.inttra.mercury.rates.commons.infrastructure.dropwizard.TestingPurposeConfig;
import com.inttra.mercury.rates.commons.infrastructure.repository.DynamoDbOptions;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;

@Data
@Builder
@EqualsAndHashCode(callSuper = false)
public class RatesApplicationConfig extends ApplicationConfiguration {

    @Valid
    @NotNull
    private DynamoDbOptions dynamoDbOptions;

    private TestingPurposeConfig testingPurposeConfig;

    private boolean swaggerEnabled;
}

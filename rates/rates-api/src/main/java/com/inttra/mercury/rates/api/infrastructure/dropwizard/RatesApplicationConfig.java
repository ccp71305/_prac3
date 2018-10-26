package com.inttra.mercury.rates.api.infrastructure.dropwizard;

import com.inttra.mercury.config.ApplicationConfiguration;
import com.inttra.mercury.rates.commons.infrastructure.aliases.CompanyNameToIdConfig;
import com.inttra.mercury.rates.commons.infrastructure.dropwizard.CachingConfigsProvider;
import com.inttra.mercury.rates.commons.infrastructure.dropwizard.TestingPurposeConfig;
import com.inttra.mercury.rates.commons.infrastructure.dropwizard.CachingConfig;
import com.inttra.mercury.rates.commons.infrastructure.repository.DynamoDbOptions;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.List;

@Data
@Builder
@EqualsAndHashCode(callSuper = false)
public class RatesApplicationConfig extends ApplicationConfiguration implements CachingConfigsProvider {

    @Valid
    @NotNull
    private DynamoDbOptions dynamoDbOptions;

    @Valid
    @NotNull
    private List<CachingConfig> cachingConfigs;

    @Valid
    @NotNull
    private CurrencyLayerConfig currencyLayerConfig;

    @Valid
    @NotNull
    private CompanyNameToIdConfig companyNameToIdConfig;

    private TestingPurposeConfig testingPurposeConfig;

    private boolean swaggerEnabled;
}

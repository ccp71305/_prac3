package com.inttra.mercury.rates.api.infrastructure.dropwizard;

import com.inttra.atlantida.bbtests.TestingPurposeConfig;
import com.inttra.atlantida.network.CachingConfigsProvider;
import com.inttra.atlantida.network.NetworkServiceConfig;
import com.inttra.atlantida.network.auth.AuthServiceConfig;
import com.inttra.atlantida.network.cache.CachingConfigs;
import com.inttra.atlantida.persistence.SimpleDynamoDbConfig;
import com.inttra.mercury.config.ApplicationConfiguration;
import com.inttra.mercury.rates.commons.application.aliasing.config.CompanyNameToIdConfig;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class RatesApplicationConfig extends ApplicationConfiguration implements CachingConfigsProvider {

    @Valid
    @NotNull
    private SimpleDynamoDbConfig dynamoDbOptions;

    @NotNull
    private NetworkServiceConfig networkServiceConfig;

    @NotNull
    private AuthServiceConfig authServiceConfig;

    private CachingConfigs cachingConfigs;

    @Valid
    @NotNull
    private CurrencyLayerConfig currencyLayerConfig;

    @Valid
    @NotNull
    private CompanyNameToIdConfig maerskCompanyNameToIdConfig;

    @Valid
    @NotNull
    private CompanyNameToIdConfig evergreenCompanyNameToIdConfig;

    private TestingPurposeConfig testingPurposeConfig;

    private boolean swaggerEnabled;
}

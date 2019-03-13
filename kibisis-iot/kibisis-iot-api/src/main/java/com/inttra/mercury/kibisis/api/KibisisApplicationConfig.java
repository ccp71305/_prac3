package com.inttra.mercury.kibisis.api;

import com.inttra.atlantida.bbtests.TestingPurposeConfig;
import com.inttra.atlantida.network.CachingConfigsProvider;
import com.inttra.atlantida.network.NetworkServiceConfig;
import com.inttra.atlantida.network.auth.AuthServiceConfig;
import com.inttra.atlantida.network.cache.CachingConfigs;
import com.inttra.atlantida.persistence.SimpleDynamoDbConfig;
import com.inttra.mercury.config.ApplicationConfiguration;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotNull;

@Data
@Builder
@EqualsAndHashCode(callSuper = false)
public class KibisisApplicationConfig extends ApplicationConfiguration implements CachingConfigsProvider {

    @NotNull
    private NetworkServiceConfig networkServiceConfig;

    @NotNull
    private AuthServiceConfig authServiceConfig;

    private CachingConfigs cachingConfigs;

    @NotNull
    private SimpleDynamoDbConfig dynamoDbConfig;

    private boolean swaggerEnabled;

    private TestingPurposeConfig testingPurposeConfig;
}

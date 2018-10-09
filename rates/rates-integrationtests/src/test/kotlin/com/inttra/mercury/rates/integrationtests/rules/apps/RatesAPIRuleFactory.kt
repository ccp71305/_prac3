package com.inttra.mercury.rates.integrationtests.rules.apps

import com.inttra.mercury.rates.api.RatesApplication
import com.inttra.mercury.rates.api.infrastructure.dropwizard.RatesApplicationConfig
import com.inttra.mercury.rates.integrationtests.rules.configs.RatesAPIRuleConfiguration
import io.dropwizard.testing.ConfigOverride
import io.dropwizard.testing.junit.DropwizardAppRule
import org.junit.rules.TestRule
import java.util.Optional

class RatesAPIRuleFactory {
    private val configPath = "conf/rates-api.yaml"

    fun create(configuration: RatesAPIRuleConfiguration): TestRule {
        val wireMockEndpoint = "http://127.0.0.1:${configuration.wireMockPort}"
        return DropwizardAppRule<RatesApplicationConfig>(RatesApplication::class.java, configPath, Optional.empty<String>(),
                ConfigOverride.config("dynamoDbOptions.tablesPrefix", "test_"),
                ConfigOverride.config("dynamoDbOptions.serviceEndpoint", "http://127.0.0.1:${configuration.dynamoPort}"),
                ConfigOverride.config("dynamoDbOptions.signingRegion", "us-east-x"),
                ConfigOverride.config("securityResources.oauthTokenValidationUri", wireMockEndpoint + "/auth/validate"),
                ConfigOverride.config("securityResources.userInfoUri", wireMockEndpoint + "/auth/validate-user"),
                ConfigOverride.config("securityResources.userPrincipalUri", wireMockEndpoint + "/auth/principal"),
                ConfigOverride.config("server.applicationConnectors[0].port", configuration.app.appPort.toString()),
                ConfigOverride.config("server.adminConnectors[0].port", configuration.app.adminAppPort.toString()),
                ConfigOverride.config("serviceDefinitions[0].uri", wireMockEndpoint),
                ConfigOverride.config("serviceDefinitions[1].uri", wireMockEndpoint),
                ConfigOverride.config("serviceDefinitions[2].uri", wireMockEndpoint),
                ConfigOverride.config("serviceDefinitions[3].uri", wireMockEndpoint),
                ConfigOverride.config("serviceDefinitions[4].uri", wireMockEndpoint),
                ConfigOverride.config("currencyLayerConfig.uri", wireMockEndpoint))
    }
}
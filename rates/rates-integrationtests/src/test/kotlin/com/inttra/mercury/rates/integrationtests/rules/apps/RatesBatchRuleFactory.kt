package com.inttra.mercury.rates.integrationtests.rules.apps

import com.inttra.mercury.rates.batch.RatesBatchApplication
import com.inttra.mercury.rates.batch.infrastructure.dropwizard.RatesBatchApplicationConfig
import com.inttra.mercury.rates.integrationtests.rules.configs.RatesBatchRuleConfiguration
import io.dropwizard.testing.ConfigOverride
import io.dropwizard.testing.junit.DropwizardAppRule
import org.junit.rules.TestRule
import java.util.Optional

class RatesBatchRuleFactory {
    private val configPath = "conf/rates-batch.yaml"

    fun create(configuration: RatesBatchRuleConfiguration): TestRule {
        val wireMockEndpoint = "http://127.0.0.1:${configuration.wireMockPort}"
        return DropwizardAppRule<RatesBatchApplicationConfig>(RatesBatchApplication::class.java, configPath, Optional.empty<String>(),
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
                ConfigOverride.config("serviceDefinitions[4].uri", wireMockEndpoint),
                ConfigOverride.config("serviceDefinitions[4].uri", wireMockEndpoint),
                ConfigOverride.config("testingPurposeConfig.sqsServiceEndpoint", "http://127.0.0.1:${configuration.sqs.port}"),
                ConfigOverride.config("testingPurposeConfig.s3ServiceEndpoint", "http://127.0.0.1:${configuration.s3.port}"))
    }
}
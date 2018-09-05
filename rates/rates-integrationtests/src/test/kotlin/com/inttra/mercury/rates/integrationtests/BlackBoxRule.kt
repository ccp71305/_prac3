package com.inttra.mercury.rates.integrationtests

import com.github.tomakehurst.wiremock.common.ConsoleNotifier
import com.github.tomakehurst.wiremock.common.SingleRootFileSource
import com.github.tomakehurst.wiremock.core.WireMockConfiguration
import com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig
import com.github.tomakehurst.wiremock.junit.WireMockRule
import com.github.tomakehurst.wiremock.standalone.JsonFileMappingsSource
import com.inttra.mercury.rates.api.RatesApplication
import com.inttra.mercury.rates.api.infrastructure.dropwizard.RatesApplicationConfig
import com.inttra.mercury.rates.batch.RatesBatchApplication
import com.inttra.mercury.rates.batch.infrastructure.dropwizard.RatesBatchApplicationConfig
import com.inttra.mercury.rates.commons.infrastructure.dropwizard.TestingPurposeConfig
import com.inttra.mercury.rates.commons.infrastructure.repository.DynamoDbOptions
import com.inttra.mercury.rates.integrationtests.utils.SocketUtils
import io.dropwizard.testing.ConfigOverride
import io.dropwizard.testing.junit.DropwizardAppRule
import org.junit.rules.RuleChain
import org.junit.rules.TestRule
import org.junit.runner.Description
import org.junit.runners.model.Statement
import java.util.Optional

class BlackBoxRule: TestRule {
    private val ruleChain: RuleChain

    private val localhostUrl = "http://127.0.0.1"

    private val wireMockConfiguration = wireMockConfiguration(SocketUtils.findFreePort())
    private val wireMockEndpoint = localhostUrl + ":" + wireMockConfiguration.portNumber()

    private val dynamoDbConfiguration = dynamoDbConfiguration(SocketUtils.findFreePort())

    private val apiPort = SocketUtils.findFreePort()
    private val apiAdminPort = SocketUtils.findFreePort()

    private val batchPort = SocketUtils.findFreePort()
    private val batchAdminPort = SocketUtils.findFreePort()

    private val log = org.slf4j.LoggerFactory.getLogger(BlackBoxRule::class.java)

    init {
        ruleChain = RuleChain
                .outerRule(WireMockRule(wireMockConfiguration))
                .around(DynamoDbServerRule(dynamoDbConfiguration, testConfiguration()))
                .around(ratesApiRule())
                .around(batchApiRule())
    }

    private fun testConfiguration(): TestingPurposeConfig {
        return TestingPurposeConfig.builder()
                .clockTime("2018-08-06T10:15:30.001Z")
                .useIntegerIdGenerator(true)
                .build()
    }

    private fun wireMockConfiguration(portNumber: Int): WireMockConfiguration {
        return wireMockConfig()
                .mappingSource(
                        JsonFileMappingsSource(
                                SingleRootFileSource("src/test/kotlin/com/inttra/mercury/rates/integrationtests/wiremock")))
                .notifier(ConsoleNotifier(true))
                .port(portNumber)
    }

    private fun dynamoDbConfiguration(portNumber: Int): DynamoDbOptions {
        return DynamoDbOptions.builder()
                .tablesPrefix("test_")
                .serviceEndpoint("$localhostUrl:$portNumber")
                .signingRegion("us-east-x")
                .build()
    }

    private fun ratesApiRule(): TestRule {
        return DropwizardAppRule<RatesApplicationConfig>(RatesApplication::class.java, "conf/rates-api.yaml", Optional.empty<String>(),
                ConfigOverride.config("dynamoDbOptions.tablesPrefix", dynamoDbConfiguration.tablesPrefix),
                ConfigOverride.config("dynamoDbOptions.serviceEndpoint", dynamoDbConfiguration.serviceEndpoint),
                ConfigOverride.config("dynamoDbOptions.signingRegion", dynamoDbConfiguration.signingRegion),
                ConfigOverride.config("securityResources.oauthTokenValidationUri", wireMockEndpoint + "/auth/validate"),
                ConfigOverride.config("securityResources.userInfoUri", wireMockEndpoint + "/auth/validate-user"),
                ConfigOverride.config("securityResources.userPrincipalUri", wireMockEndpoint + "/auth/principal"),
                ConfigOverride.config("server.applicationConnectors[0].port", apiPort.toString()),
                ConfigOverride.config("server.adminConnectors[0].port", apiAdminPort.toString()),
                ConfigOverride.config("serviceDefinitions[0].uri", wireMockEndpoint),
                ConfigOverride.config("serviceDefinitions[1].uri", wireMockEndpoint),
                ConfigOverride.config("serviceDefinitions[2].uri", wireMockEndpoint),
                ConfigOverride.config("serviceDefinitions[3].uri", wireMockEndpoint),
                ConfigOverride.config("serviceDefinitions[4].uri", wireMockEndpoint))
    }

    private fun batchApiRule(): TestRule {
        return DropwizardAppRule<RatesBatchApplicationConfig>(RatesBatchApplication::class.java, "conf/rates-batch.yaml", Optional.empty<String>(),
                ConfigOverride.config("dynamoDbOptions.tablesPrefix", dynamoDbConfiguration.tablesPrefix),
                ConfigOverride.config("dynamoDbOptions.serviceEndpoint", dynamoDbConfiguration.serviceEndpoint),
                ConfigOverride.config("dynamoDbOptions.signingRegion", dynamoDbConfiguration.signingRegion),
                ConfigOverride.config("securityResources.oauthTokenValidationUri", wireMockEndpoint + "/auth/validate"),
                ConfigOverride.config("securityResources.userInfoUri", wireMockEndpoint + "/auth/validate-user"),
                ConfigOverride.config("securityResources.userPrincipalUri", wireMockEndpoint + "/auth/principal"),
                ConfigOverride.config("server.applicationConnectors[0].port", batchPort.toString()),
                ConfigOverride.config("server.adminConnectors[0].port", batchAdminPort.toString()),
                ConfigOverride.config("serviceDefinitions[0].uri", wireMockEndpoint),
                ConfigOverride.config("serviceDefinitions[1].uri", wireMockEndpoint),
                ConfigOverride.config("serviceDefinitions[2].uri", wireMockEndpoint),
                ConfigOverride.config("serviceDefinitions[3].uri", wireMockEndpoint),
                ConfigOverride.config("serviceDefinitions[4].uri", wireMockEndpoint))
    }

    override fun apply(base: Statement, description: Description): Statement {
        log.info("WireMock endpoint at $wireMockEndpoint")
        log.info("DynamoDb endpoint at ${dynamoDbConfiguration.serviceEndpoint}")
        log.info("Rates API endpoint at $localhostUrl:$apiPort")
        log.info("Rates API admin endpoint at $localhostUrl:$apiAdminPort")
        log.info("Rates Batch endpoint at $localhostUrl:$batchPort")
        log.info("Rates Batch admin endpoint at $localhostUrl:$batchAdminPort")

        return ruleChain.apply(base, description)
    }

    fun applicationUrl(): String {
        return localhostUrl + ":" + apiPort
    }
}
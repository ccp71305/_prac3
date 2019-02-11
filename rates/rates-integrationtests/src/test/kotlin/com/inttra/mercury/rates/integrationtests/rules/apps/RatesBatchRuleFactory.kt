package com.inttra.mercury.rates.integrationtests.rules.apps

import com.inttra.atlantida.utils.SocketUtils
import com.inttra.mercury.rates.batch.RatesBatchApplication
import com.inttra.mercury.rates.batch.infrastructure.dropwizard.RatesBatchApplicationConfig
import io.dropwizard.testing.ConfigOverride
import io.dropwizard.testing.junit.DropwizardAppRule
import org.junit.rules.TestRule
import java.util.Optional

class RatesBatchRuleFactory {
    private val configPath = "conf/rates-batch.yaml"


    val appPort = SocketUtils.findFreePort()
    val adminAppPort = SocketUtils.findFreePort()

    fun create(wireMockPort: Int, dynamoPort: Int, sqsPort: Int, s3Port: Int,
               snsLogFile: String, clockFilePath: String, dynamoPrefix: String, clockTime: String): TestRule {
        val wireMockEndpoint = "http://127.0.0.1:$wireMockPort"
        return DropwizardAppRule<RatesBatchApplicationConfig>(RatesBatchApplication::class.java, configPath, Optional.empty<String>(),
                ConfigOverride.config("dynamoDbOptions.tablesPrefix", dynamoPrefix),
                ConfigOverride.config("securityResources.oauthTokenValidationUri", "$wireMockEndpoint/auth/validate"),
                ConfigOverride.config("securityResources.userInfoUri", "$wireMockEndpoint/auth/validate-user"),
                ConfigOverride.config("securityResources.userPrincipalUri", "$wireMockEndpoint/auth/principal"),
                ConfigOverride.config("server.applicationConnectors[0].port", appPort.toString()),
                ConfigOverride.config("server.adminConnectors[0].port", adminAppPort.toString()),
                ConfigOverride.config("networkServiceConfig.uri", wireMockEndpoint),
                ConfigOverride.config("authServiceConfig.uri", wireMockEndpoint),
                ConfigOverride.config("testingPurposeConfig.clockFilePath", clockFilePath),
                ConfigOverride.config("testingPurposeConfig.clockTime", clockTime),
                ConfigOverride.config("testingPurposeConfig.dynamoAWSEndpoint.serviceEndpoint", "http://127.0.0.1:$dynamoPort"),
                ConfigOverride.config("testingPurposeConfig.sqsAWSEndpoint.serviceEndpoint", "http://127.0.0.1:$sqsPort"),
                ConfigOverride.config("testingPurposeConfig.s3AWSEndpoint.serviceEndpoint", "http://127.0.0.1:$s3Port"),
                ConfigOverride.config("testingPurposeConfig.snsLogToFile", snsLogFile))
    }
}
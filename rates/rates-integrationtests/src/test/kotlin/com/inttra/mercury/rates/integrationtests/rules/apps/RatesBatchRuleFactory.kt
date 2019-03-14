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
    private val uniqueConfigPrefix = "BATCH"

    val appPort = SocketUtils.findFreePort()
    val adminAppPort = SocketUtils.findFreePort()

    fun create(wireMockPort: Int, dynamoPort: Int, sqsPort: Int, s3Port: Int,
               snsLogFile: String, clockFilePath: String, dynamoPrefix: String, clockTime: String): TestRule {
        val wireMockEndpoint = "http://127.0.0.1:$wireMockPort"
        return DropwizardAppRule<RatesBatchApplicationConfig>(RatesBatchApplication::class.java, configPath, Optional.of(uniqueConfigPrefix),
                ConfigOverride.config(uniqueConfigPrefix, "dynamoDbOptions.tablesPrefix", dynamoPrefix),
                ConfigOverride.config(uniqueConfigPrefix, "securityResources.oauthTokenValidationUri", "$wireMockEndpoint/auth/validate"),
                ConfigOverride.config(uniqueConfigPrefix, "securityResources.userInfoUri", "$wireMockEndpoint/auth/validate-user"),
                ConfigOverride.config(uniqueConfigPrefix, "securityResources.userPrincipalUri", "$wireMockEndpoint/auth/principal"),
                ConfigOverride.config(uniqueConfigPrefix, "server.applicationConnectors[0].port", appPort.toString()),
                ConfigOverride.config(uniqueConfigPrefix, "server.adminConnectors[0].port", adminAppPort.toString()),
                ConfigOverride.config(uniqueConfigPrefix, "networkServiceConfig.uri", wireMockEndpoint),
                ConfigOverride.config(uniqueConfigPrefix, "authServiceConfig.uri", wireMockEndpoint),
                ConfigOverride.config(uniqueConfigPrefix, "uploadServiceConfig.uri", wireMockEndpoint),
                ConfigOverride.config(uniqueConfigPrefix, "testingPurposeConfig.clockFilePath", clockFilePath),
                ConfigOverride.config(uniqueConfigPrefix, "testingPurposeConfig.clockTime", clockTime),
                ConfigOverride.config(uniqueConfigPrefix, "testingPurposeConfig.dynamoAWSEndpoint.serviceEndpoint", "http://127.0.0.1:$dynamoPort"),
                ConfigOverride.config(uniqueConfigPrefix, "testingPurposeConfig.sqsAWSEndpoint.serviceEndpoint", "http://127.0.0.1:$sqsPort"),
                ConfigOverride.config(uniqueConfigPrefix, "testingPurposeConfig.s3AWSEndpoint.serviceEndpoint", "http://127.0.0.1:$s3Port"),
                ConfigOverride.config(uniqueConfigPrefix, "testingPurposeConfig.snsLogToFile", snsLogFile))
    }
}
package com.inttra.mercury.cfast.batch

import com.inttra.atlantida.utils.SocketUtils
import com.inttra.mercury.cfast.batch.infrastructure.configs.CfastBatchApplicationConfig
import io.dropwizard.testing.ConfigOverride
import io.dropwizard.testing.junit.DropwizardAppRule
import org.junit.rules.TestRule
import java.util.Optional

class CfastBatchRuleFactory {
    private val configPath = "conf/app-test.yaml"
    val appPort = SocketUtils.findFreePort()
    val appAdminPort = SocketUtils.findFreePort()

    fun create(wireMockPort: Int, dynamoPort: Int, sqsPort: Int, s3Port: Int, tablesPrefix: String, snsLogFile: String): TestRule {
        val wireMockEndpoint = "http://127.0.0.1:$wireMockPort"
        return DropwizardAppRule<CfastBatchApplicationConfig>(CfastBatchApplication::class.java, configPath, Optional.empty<String>(),
                ConfigOverride.config("securityResources.oauthTokenValidationUri", wireMockEndpoint + "/auth/validate"),
                ConfigOverride.config("securityResources.userInfoUri", wireMockEndpoint + "/auth/validate-user"),
                ConfigOverride.config("securityResources.userPrincipalUri", wireMockEndpoint + "/auth/principal"),
                ConfigOverride.config("server.applicationConnectors[0].port", appPort.toString()),
                ConfigOverride.config("server.adminConnectors[0].port", appAdminPort.toString()),
                ConfigOverride.config("serviceDefinitions[0].uri", wireMockEndpoint),
                ConfigOverride.config("serviceDefinitions[1].uri", wireMockEndpoint),
                ConfigOverride.config("serviceDefinitions[2].uri", wireMockEndpoint),
                ConfigOverride.config("serviceDefinitions[3].uri", wireMockEndpoint),
                ConfigOverride.config("serviceDefinitions[4].uri", wireMockEndpoint),
                ConfigOverride.config("serviceDefinitions[4].uri", wireMockEndpoint),
                ConfigOverride.config("serviceDefinitions[4].uri", wireMockEndpoint),
                ConfigOverride.config("dynamoDbOptions.tablesPrefix", tablesPrefix),
                ConfigOverride.config("testingPurposeConfig.dynamoAWSEndpoint.serviceEndpoint", "http://127.0.0.1:$dynamoPort"),
                ConfigOverride.config("testingPurposeConfig.sqsAWSEndpoint.serviceEndpoint", "http://127.0.0.1:$sqsPort"),
                ConfigOverride.config("testingPurposeConfig.s3AWSEndpoint.serviceEndpoint", "http://127.0.0.1:$s3Port"),
                ConfigOverride.config("testingPurposeConfig.snsLogToFile", snsLogFile))
    }
}
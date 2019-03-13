package com.inttra.mercury.kibisis.api

import com.inttra.atlantida.utils.SocketUtils
import io.dropwizard.testing.ConfigOverride
import io.dropwizard.testing.junit.DropwizardAppRule
import org.junit.rules.TestRule
import java.util.Optional

class KibisisAPIRuleFactory {
    private val configPath = "conf/kibisis-api.yaml"

    val appPort = SocketUtils.findFreePort()
    val adminAppPort = SocketUtils.findFreePort()

    fun create(wireMockPort: Int, dynamoPort: Int, clockFilePath: String, clockTime: String): TestRule {
        val wireMockEndpoint = "http://127.0.0.1:$wireMockPort"
        return DropwizardAppRule<KibisisApplicationConfig>(KibisisApplication::class.java, configPath, Optional.empty<String>(),
                ConfigOverride.config("securityResources.oauthTokenValidationUri", "$wireMockEndpoint/auth/validate"),
                ConfigOverride.config("securityResources.userInfoUri", "$wireMockEndpoint/auth/validate-user"),
                ConfigOverride.config("securityResources.userPrincipalUri", "$wireMockEndpoint/auth/principal"),
                ConfigOverride.config("networkServiceConfig.uri", wireMockEndpoint),
                ConfigOverride.config("authServiceConfig.uri", wireMockEndpoint),
                ConfigOverride.config("server.applicationConnectors[0].port", appPort.toString()),
                ConfigOverride.config("server.adminConnectors[0].port", adminAppPort.toString()),
                ConfigOverride.config("testingPurposeConfig.clockFilePath", clockFilePath),
                ConfigOverride.config("testingPurposeConfig.dynamoAWSEndpoint.serviceEndpoint", "http://127.0.0.1:$dynamoPort"),
                ConfigOverride.config("testingPurposeConfig.clockTime", clockTime))
    }
}
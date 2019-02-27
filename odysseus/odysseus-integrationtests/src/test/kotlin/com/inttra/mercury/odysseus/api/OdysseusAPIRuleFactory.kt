package com.inttra.mercury.odysseus.api

import com.inttra.atlantida.utils.SocketUtils
import io.dropwizard.testing.ConfigOverride
import io.dropwizard.testing.junit.DropwizardAppRule
import org.junit.rules.TestRule
import java.util.Optional

class OdysseusAPIRuleFactory {
    private val configPath = "conf/odysseus-api.yaml"

    val appPort = SocketUtils.findFreePort()
    val adminAppPort = SocketUtils.findFreePort()

    fun create(wireMockPort: Int, s3Port: Int, clockFilePath: String, clockTime: String): TestRule {
        val wireMockEndpoint = "http://127.0.0.1:$wireMockPort"
        return DropwizardAppRule<OdysseusApplicationConfig>(OdysseusApplication::class.java, configPath, Optional.empty<String>(),
                ConfigOverride.config("securityResources.oauthTokenValidationUri", "$wireMockEndpoint/auth/validate"),
                ConfigOverride.config("securityResources.userInfoUri", "$wireMockEndpoint/auth/validate-user"),
                ConfigOverride.config("securityResources.userPrincipalUri", "$wireMockEndpoint/auth/principal"),
                ConfigOverride.config("networkServiceConfig.uri", wireMockEndpoint),
                ConfigOverride.config("authServiceConfig.uri", wireMockEndpoint),
                ConfigOverride.config("server.applicationConnectors[0].port", appPort.toString()),
                ConfigOverride.config("server.adminConnectors[0].port", adminAppPort.toString()),
                ConfigOverride.config("testingPurposeConfig.clockFilePath", clockFilePath),
                ConfigOverride.config("testingPurposeConfig.s3AWSEndpoint.serviceEndpoint", "http://127.0.0.1:$s3Port"),
                ConfigOverride.config("testingPurposeConfig.clockTime", clockTime))
    }
}
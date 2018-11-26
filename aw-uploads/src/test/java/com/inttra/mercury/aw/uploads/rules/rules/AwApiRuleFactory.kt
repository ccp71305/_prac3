package com.inttra.mercury.aw.uploads.rules.rules

import com.inttra.mercury.aw.uploads.AwUploadsApplication
import com.inttra.mercury.aw.uploads.infrastructure.dropwizard.AwUploadsApplicationConfiguration
import com.inttra.mercury.aw.uploads.rules.configs.AwApiRuleConfiguration
import io.dropwizard.testing.ConfigOverride
import io.dropwizard.testing.junit.DropwizardAppRule
import org.junit.rules.TestRule
import java.util.Optional

class AwApiRuleFactory {
    private val configPath = "src/test/java/com/inttra/mercury/aw/uploads/rules/configs/aw-api.yaml"

    fun create(configuration: AwApiRuleConfiguration): TestRule {
        val wireMockEndpoint = "http://127.0.0.1:${configuration.wireMockPort}"
        return DropwizardAppRule<AwUploadsApplicationConfiguration>(AwUploadsApplication::class.java, configPath, Optional.empty<String>(),
                ConfigOverride.config("securityResources.oauthTokenValidationUri", wireMockEndpoint + "/auth/validate"),
                ConfigOverride.config("securityResources.userInfoUri", wireMockEndpoint + "/auth/validate-user"),
                ConfigOverride.config("securityResources.userPrincipalUri", wireMockEndpoint + "/auth/principal"),
                ConfigOverride.config("server.applicationConnectors[0].port", configuration.appConfiguration.appPort.toString()),
                ConfigOverride.config("server.adminConnectors[0].port", configuration.appConfiguration.adminAppPort.toString()),
                ConfigOverride.config("serviceDefinitions[0].uri", wireMockEndpoint),
                ConfigOverride.config("serviceDefinitions[1].uri", wireMockEndpoint),
                ConfigOverride.config("serviceDefinitions[2].uri", wireMockEndpoint),
                ConfigOverride.config("serviceDefinitions[3].uri", wireMockEndpoint),
                ConfigOverride.config("serviceDefinitions[4].uri", wireMockEndpoint),
                ConfigOverride.config("testConfiguration.s3AWSConfiguration.endpoint", "http://localhost:${configuration.s3Configuration.port}"),
                ConfigOverride.config("testConfiguration.s3AWSConfiguration.region", "howDoYouDoSir"))
    }
}
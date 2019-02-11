package com.inttra.mercury.aw.uploads.rules

import com.inttra.atlantida.utils.SocketUtils
import com.inttra.mercury.aw.uploads.AwUploadsApplication
import com.inttra.mercury.aw.uploads.infrastructure.dropwizard.AwUploadsApplicationConfiguration
import io.dropwizard.testing.ConfigOverride
import io.dropwizard.testing.junit.DropwizardAppRule
import org.junit.rules.TestRule
import java.util.Optional

class AwUploadsAppRuleFactory {
    private val configPath = "conf/app-test.yaml"
    val appPort = SocketUtils.findFreePort()
    val adminAppPort = SocketUtils.findFreePort()

    fun create(wiremockPort: Int, s3Port: Int, dynamoPort: Int, tablePrefix: String,
               fileStorageBucket: String,
               clockFilePath: String): TestRule {
        val wireMockEndpoint = "http://127.0.0.1:$wiremockPort"
        return DropwizardAppRule<AwUploadsApplicationConfiguration>(AwUploadsApplication::class.java, configPath, Optional.empty<String>(),
                ConfigOverride.config("securityResources.oauthTokenValidationUri", wireMockEndpoint + "/auth/validate"),
                ConfigOverride.config("securityResources.userInfoUri", wireMockEndpoint + "/auth/validate-user"),
                ConfigOverride.config("securityResources.userPrincipalUri", wireMockEndpoint + "/auth/principal"),
                ConfigOverride.config("server.applicationConnectors[0].port", appPort.toString()),
                ConfigOverride.config("server.adminConnectors[0].port", adminAppPort.toString()),
                ConfigOverride.config("networkServiceConfig.uri", wireMockEndpoint),
                ConfigOverride.config("authServiceConfig.uri", wireMockEndpoint),
                ConfigOverride.config("testingPurposeConfig.s3AWSEndpoint.serviceEndpoint", "http://localhost:$s3Port"),
                ConfigOverride.config("testingPurposeConfig.dynamoAWSEndpoint.serviceEndpoint", "http://localhost:$dynamoPort"),
                ConfigOverride.config("testingPurposeConfig.clockFilePath", clockFilePath),
                ConfigOverride.config("ratesFileStorageConfig.bucket", fileStorageBucket),
                ConfigOverride.config("dynamoDbConfig.tablesPrefix", tablePrefix))
    }
}
package com.inttra.mercury.rates.integrationtests

import com.amazonaws.services.dynamodbv2.local.main.ServerRunner
import com.amazonaws.services.dynamodbv2.local.server.DynamoDBProxyServer
import com.inttra.mercury.rates.commons.infrastructure.dropwizard.TestingPurposeConfig
import com.inttra.mercury.rates.commons.infrastructure.repository.DynamoDbModule
import com.inttra.mercury.rates.commons.infrastructure.repository.DynamoDbOptions
import com.inttra.mercury.rates.commons.infrastructure.repository.DynamoResourceCreator
import lombok.SneakyThrows
import org.junit.rules.ExternalResource

class DynamoDbServerRule(val dynamoDbOptions: DynamoDbOptions, val testConfiguration: TestingPurposeConfig) : ExternalResource() {
    private var dynamoDBProxyServer: DynamoDBProxyServer? = null

    init {
        // This one should be copied during test-compile time. If project's basedir does not contains a folder
        // named 'native-libs' please try '$ mvn clean install' from command line first
        System.setProperty("sqlite4java.library.path", "native-libs")
    }

    @SneakyThrows
    override fun before() {
        val port = dynamoDbOptions.serviceEndpoint.substringAfterLast(':')
        val localArgs = arrayOf("-inMemory", "-sharedDb", "-port", port)
        dynamoDBProxyServer = ServerRunner.createServerFromCommandLineArgs(localArgs)
        dynamoDBProxyServer!!.start()

        DynamoResourceCreator().createResources(
                BootstrapModule(dynamoDbOptions, testConfiguration),
                DynamoDbModule())
    }

    @SneakyThrows
    override fun after() {
        if (dynamoDBProxyServer != null) {
            dynamoDBProxyServer!!.stop()
        }
    }
}

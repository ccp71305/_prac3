package com.inttra.mercury.rates.integrationtests.rules.external.resources

import com.amazonaws.services.dynamodbv2.local.main.ServerRunner
import com.amazonaws.services.dynamodbv2.local.server.DynamoDBProxyServer
import com.google.inject.Injector
import com.inttra.mercury.rates.commons.infrastructure.dropwizard.PodConfiguration
import com.inttra.mercury.rates.commons.infrastructure.repository.DynamoDbOptions
import com.inttra.mercury.rates.commons.infrastructure.repository.DynamoResourceCreator
import org.junit.rules.ExternalResource

class EmbeddedDynamoDBRule(val port: Int): ExternalResource() {
    private lateinit var server: DynamoDBProxyServer
    lateinit var injector: Injector

    init {
        // This one should be copied during test-compile time. If project's basedir does not contains a folder
        // named 'native-libs' please try '$ mvn clean install' from command line first
        System.setProperty("sqlite4java.library.path", "native-libs")
    }

    override fun before() {
        val localArgs = arrayOf("-inMemory", "-sharedDb", "-port", port.toString())
        server = ServerRunner.createServerFromCommandLineArgs(localArgs)
        server.start()

        createResources()
    }

    private fun createResources() {
        injector = DynamoResourceCreator()
                .createResources(
                        StandAloneDynamoDBModule(
                                dynamoDBConfiguration(port),
                                podConfiguration())
                )
    }

    private fun podConfiguration(): PodConfiguration {
        return PodConfiguration.builder()
                .numberOfApplicationInstances(1)
                .build()
    }

    private fun dynamoDBConfiguration(port: Int): DynamoDbOptions {
        return DynamoDbOptions.builder()
                .tablesPrefix("test_")
                .signingRegion("us-east-x")
                .serviceEndpoint("http://127.0.0.1:$port")
                .build()
    }

    override fun after() {
        server.stop()
    }
}
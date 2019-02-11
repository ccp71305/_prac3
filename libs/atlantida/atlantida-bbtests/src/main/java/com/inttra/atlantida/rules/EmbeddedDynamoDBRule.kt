package com.inttra.atlantida.rules

import com.amazonaws.auth.AWSStaticCredentialsProvider
import com.amazonaws.auth.BasicAWSCredentials
import com.amazonaws.client.builder.AwsClientBuilder
import com.amazonaws.services.dynamodbv2.AmazonDynamoDB
import com.amazonaws.services.dynamodbv2.AmazonDynamoDBClientBuilder
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig
import com.amazonaws.services.dynamodbv2.local.main.ServerRunner
import com.amazonaws.services.dynamodbv2.local.server.DynamoDBProxyServer
import com.google.inject.Module
import com.inttra.atlantida.SimpleAWSEndpointConfig
import com.inttra.atlantida.persistence.DynamoClientModule
import com.inttra.atlantida.persistence.SimpleDynamoDbConfig
import com.inttra.atlantida.utils.SocketUtils
import org.junit.rules.ExternalResource

class EmbeddedDynamoDBRule(val setUpBlock: AmazonDynamoDB.() -> Unit = {}) : ExternalResource() {
    private lateinit var dynamoDBProxyServer: DynamoDBProxyServer
    val port = SocketUtils.findFreePort()
    val endpointConfiguration = AwsClientBuilder.EndpointConfiguration("http://127.0.0.1:$port", "us-east-x")
    val dynamoDbClient = createDynamoDbClient()

    init {
        // This one should be copied during test-compile time. If project's basedir does not contains a folder
        // named 'native-libs' please try '$ mvn clean install' from command line first
        System.setProperty("sqlite4java.library.path", "target/native-libs")
    }

    override fun before() {
        start()
    }

    override fun after() {
        stop()
    }

    fun start() {
        val localArgs = arrayOf("-inMemory", "-sharedDb", "-port", port.toString())
        dynamoDBProxyServer = ServerRunner.createServerFromCommandLineArgs(localArgs)
        dynamoDBProxyServer.start()
        dynamoDbClient.apply(setUpBlock)
    }

    fun stop() {
        dynamoDBProxyServer.stop()
    }

    fun createDynamoDbClient(): AmazonDynamoDB {
        return AmazonDynamoDBClientBuilder.standard()
                .withCredentials(AWSStaticCredentialsProvider(BasicAWSCredentials("fake", "fake")))
                .withEndpointConfiguration(endpointConfiguration)
                .build()
    }

    fun createDynamoDbMapper(tablesPrefix: String): DynamoDBMapper {
        val dbMapperConfig = DynamoDBMapperConfig.builder()
                .withTableNameOverride(DynamoDBMapperConfig.TableNameOverride.withTableNamePrefix(tablesPrefix))
                .build()
        return DynamoDBMapper(dynamoDbClient, dbMapperConfig)
    }

    fun createStandAloneModule(tablePrefix: String): Module {
        return DynamoClientModule(SimpleDynamoDbConfig(tablePrefix),
                SimpleAWSEndpointConfig(endpointConfiguration.serviceEndpoint))
    }
}
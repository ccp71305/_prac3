package com.inttra.mercury.rates.integrationtests.rules.external.resources

import com.amazonaws.client.builder.AwsClientBuilder
import com.amazonaws.services.sqs.AmazonSQSClientBuilder
import com.inttra.mercury.rates.integrationtests.rules.configs.SQSConfiguration
import org.elasticmq.rest.sqs.SQSRestServer
import org.elasticmq.rest.sqs.SQSRestServerBuilder
import org.junit.rules.ExternalResource

class EmbeddedSQSRule(val configuration: SQSConfiguration): ExternalResource() {
    private lateinit var server: SQSRestServer

    override fun before() {
        server = SQSRestServerBuilder
                .withPort(configuration.port)
                .start()

        createResources()
    }

    private fun createResources() {
        val client = AmazonSQSClientBuilder.standard()
                .withEndpointConfiguration(
                        AwsClientBuilder
                                .EndpointConfiguration("http://127.0.0.1:${configuration.port}", "x"))
                .build()
        client.createQueue(configuration.dynamoQueueName)
        client.createQueue(configuration.dynamoQueueNameDlq)
        client.createQueue(configuration.inboundQueueName)
        client.createQueue(configuration.inboundQueueNameDlq)
    }

    override fun after() {
        server.stopAndWait()
    }
}
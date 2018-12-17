package com.inttra.atlantida.rules

import com.amazonaws.auth.AWSStaticCredentialsProvider
import com.amazonaws.auth.AnonymousAWSCredentials
import com.amazonaws.client.builder.AwsClientBuilder
import com.amazonaws.services.sqs.AmazonSQS
import com.amazonaws.services.sqs.AmazonSQSClientBuilder
import com.inttra.atlantida.utils.SocketUtils
import org.elasticmq.rest.sqs.SQSRestServer
import org.elasticmq.rest.sqs.SQSRestServerBuilder
import org.junit.rules.ExternalResource

class EmbeddedSQSRule(val setUpBlock: AmazonSQS.() -> Unit) : ExternalResource() {
    private lateinit var sqsServer: SQSRestServer
    val port = SocketUtils.findFreePort()
    val sqsClient = createSQSClient()

    override fun before() {
        sqsServer = SQSRestServerBuilder
                .withPort(port)
                .start()
        sqsServer.waitUntilStarted()
        sqsClient.apply(setUpBlock)
    }

    override fun after() {
        sqsServer.stopAndWait()
    }

    fun createSQSClient(): AmazonSQS {
        val endpointConfiguration = AwsClientBuilder
                .EndpointConfiguration("http://127.0.0.1:$port", "elasticmq")
        return AmazonSQSClientBuilder.standard()
                .withCredentials(AWSStaticCredentialsProvider(AnonymousAWSCredentials()))
                .withEndpointConfiguration(endpointConfiguration)
                .build()
    }
}
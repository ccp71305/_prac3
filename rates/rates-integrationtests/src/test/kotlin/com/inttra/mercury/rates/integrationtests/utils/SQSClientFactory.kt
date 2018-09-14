package com.inttra.mercury.rates.integrationtests.utils

import com.amazonaws.client.builder.AwsClientBuilder
import com.amazonaws.services.sqs.AmazonSQS
import com.amazonaws.services.sqs.AmazonSQSClientBuilder

class SQSClientFactory {
    fun create(port: Int): AmazonSQS {
        val awsClient = AwsClientBuilder
                .EndpointConfiguration("http://127.0.0.1:$port", "elasticmq")
        return AmazonSQSClientBuilder.standard()
                .withEndpointConfiguration(awsClient)
                .build()
    }
}
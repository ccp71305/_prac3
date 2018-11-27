package com.inttra.mercury.queue.utils

import com.amazonaws.client.builder.AwsClientBuilder
import com.amazonaws.services.sqs.AmazonSQS
import com.amazonaws.services.sqs.AmazonSQSClientBuilder

class SQSClientFactory {
    companion object {
        fun create(port: Int): AmazonSQS {
            return AmazonSQSClientBuilder.standard()
                    .withEndpointConfiguration(
                            AwsClientBuilder
                                    .EndpointConfiguration("http://127.0.0.1:${port}", "x"))
                    .build()
        }
    }
}
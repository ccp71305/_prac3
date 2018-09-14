package com.inttra.mercury.rates.integrationtests.utils

import com.amazonaws.client.builder.AwsClientBuilder
import com.amazonaws.services.s3.AmazonS3
import com.amazonaws.services.s3.AmazonS3ClientBuilder

class S3ClientFactory {
    fun create(port: Int): AmazonS3 {
        val awsClient = AwsClientBuilder
                .EndpointConfiguration("http://127.0.0.1:$port", "x")
        return AmazonS3ClientBuilder.standard()
                .withEndpointConfiguration(awsClient)
                .build()
    }
}
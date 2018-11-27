package com.inttra.atlantida.rules

import com.amazonaws.auth.AWSStaticCredentialsProvider
import com.amazonaws.auth.AnonymousAWSCredentials
import com.amazonaws.client.builder.AwsClientBuilder
import com.amazonaws.services.s3.AmazonS3
import com.amazonaws.services.s3.AmazonS3ClientBuilder
import com.inttra.atlantida.utils.SocketUtils
import io.findify.s3mock.S3Mock
import org.junit.rules.ExternalResource


class EmbeddedS3Rule(val setUpBlock: AmazonS3.() -> Unit) : ExternalResource() {
    val port = SocketUtils.findFreePort()
    private lateinit var s3Server: S3Mock
    val s3Client = createS3Client()

    override fun before() {
        s3Server = S3Mock.Builder()
                .withPort(port)
                .withInMemoryBackend()
                .build()
        s3Server.start()
        s3Client.apply(setUpBlock)
    }

    override fun after() {
        s3Server.stop()
    }

    fun createS3Client(): AmazonS3 {
        val endpointConfiguration = AwsClientBuilder.EndpointConfiguration("http://127.0.0.1:$port", "us-east-x")
        return AmazonS3ClientBuilder
                .standard()
                .withPathStyleAccessEnabled(true)
                .withEndpointConfiguration(endpointConfiguration)
                .withCredentials(AWSStaticCredentialsProvider(AnonymousAWSCredentials()))
                .build()
    }
}
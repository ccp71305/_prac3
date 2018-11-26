package com.inttra.mercury.aw.uploads.rules.rules

import com.inttra.mercury.aw.uploads.rules.configs.S3Configuration
import com.inttra.mercury.aw.uploads.utils.S3ClientFactory
import io.findify.s3mock.S3Mock
import org.junit.rules.ExternalResource


class EmbeddedS3Rule(val configuration: S3Configuration) : ExternalResource() {
    private lateinit var server: S3Mock

    override fun before() {
        server = S3Mock.Builder()
                .withPort(configuration.port)
                .withInMemoryBackend()
                .build()
        server.start()

        createInitialBucket()
    }

    private fun createInitialBucket() {
        val client = S3ClientFactory().create(configuration.port)
        client.createBucket(configuration.bucket)
    }

    override fun after() {
        server.stop()
    }
}
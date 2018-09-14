package com.inttra.mercury.rates.integrationtests.rules.external.resources

import com.adobe.testing.s3mock.S3MockApplication
import com.inttra.mercury.rates.integrationtests.rules.configs.S3Configuration
import org.junit.rules.ExternalResource
import java.util.HashMap


class EmbeddedS3Rule(val configuration: S3Configuration) : ExternalResource() {
    private lateinit var server: S3MockApplication

    override fun before() {
        server = S3MockApplication.start(configuration())
    }

    override fun after() {
        server.stop()
    }

    private fun configuration(): Map<String, Any> {
        val configMap = HashMap<String, Any>()
        configMap[S3MockApplication.PROP_HTTPS_PORT] = "0"
        configMap[S3MockApplication.PROP_HTTP_PORT] = configuration.port.toString()
        configMap[S3MockApplication.PROP_SILENT] = true
        configMap[S3MockApplication.PROP_INITIAL_BUCKETS] = configuration.bucket
        return configMap
    }
}
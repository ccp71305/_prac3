package com.inttra.mercury.queue.utils

import org.elasticmq.rest.sqs.SQSRestServer
import org.elasticmq.rest.sqs.SQSRestServerBuilder
import org.junit.rules.ExternalResource

class EmbeddedSQSRule(val port: Int) : ExternalResource() {
    private lateinit var server: SQSRestServer

    override fun before() {
        server = SQSRestServerBuilder
                .withPort(port)
                .start()
        server.waitUntilStarted()
    }

    override fun after() {
        server.stopAndWait()
    }
}
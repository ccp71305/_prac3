package com.inttra.mercury.queue

import com.google.inject.Guice
import com.inttra.atlantida.SimpleAWSEndpointConfig
import com.inttra.atlantida.queue.QueueConfig
import com.inttra.atlantida.queue.QueueMessage
import com.inttra.atlantida.queue.SimpleQueueConfig
import com.inttra.atlantida.queue.SimpleQueueMessage
import com.inttra.mercury.queue.utils.DummyQueueMessagesHandler
import com.inttra.mercury.queue.utils.EmbeddedSQSRule
import com.inttra.mercury.queue.utils.SQSClientFactory
import com.inttra.mercury.queue.utils.SocketUtils
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import org.assertj.core.api.Assertions.assertThat
import org.awaitility.Awaitility
import org.junit.Rule
import org.junit.Test
import java.util.UUID
import java.util.concurrent.TimeUnit

class IntegrationTest {
    private val port = SocketUtils.findFreePort()
    @get:Rule
    val embeddedSQSRule = EmbeddedSQSRule(port)
    private val injector = Guice.createInjector(
            SQSClientModule(SimpleAWSEndpointConfig.builder()
                    .serviceEndpoint("http://127.0.0.1:$port")
                    .signingRegion("x").build()))
    private val queueReactorFactory = injector.getInstance(QueueReactorFactory::class.java)
    private val sqsClient = SQSClientFactory.create(port)

    @Test
    fun `should poll messages`() {
        //given
        val queueConfig = queueConfig("myTestQueue")
        sqsClient.createQueue(queueConfig.queueName)

        val messagesHandler = DummyQueueMessagesHandler()
        val queueReactor = queueReactorFactory.create(queueConfig, messagesHandler)

        val dropOffQueue = SQSDropOffQueue(sqsClient, queueConfig.queueName)

        val messages = (0 until 5).map { message() }
        messages.forEach { dropOffQueue.put(it) }

        try {
            //when
            GlobalScope.launch {
                queueReactor.run()
            }

            //then
            messagesHandler.receivedMessages()
            Awaitility.await()
                    .pollDelay(1, TimeUnit.SECONDS)
                    .pollInterval(1, TimeUnit.SECONDS)
                    .atMost(31, TimeUnit.SECONDS)
                    .untilAsserted {
                        assertThat(messagesHandler.receivedMessages().map { it.body })
                                .containsExactlyInAnyOrder(*messages.map { it.body }.toTypedArray())
                    }
        } finally {
            queueReactor.shutdown()
            Awaitility.await()
                    .atMost(20, TimeUnit.SECONDS)
                    .until {
                        queueReactor.isStopped
                    }
        }
    }

    private fun queueConfig(queueName: String): QueueConfig {
        return SimpleQueueConfig.builder()
                .queueName(queueName)
                .deadLetterQueueName(queueName + "Dlq")
                .maxMessagesPerPoll(1)
                .visibilityTimeoutSeconds(20)
                .pollWaitTimeSeconds(1)
                .build()
    }

    private fun message(): QueueMessage {
        return SimpleQueueMessage.builder()
                .receiptHandle("abc")
                .messageId("msgId")
                .body(UUID.randomUUID().toString())
                .build()
    }
}
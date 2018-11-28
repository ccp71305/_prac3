package com.inttra.mercury.queue

import com.inttra.atlantida.queue.QueueConfig
import com.inttra.atlantida.queue.QueueMessage
import com.inttra.atlantida.queue.SimpleQueueConfig
import com.inttra.atlantida.queue.SimpleQueueMessage
import com.inttra.atlantida.rules.EmbeddedSQSRule
import org.assertj.core.api.Assertions.assertThat
import org.awaitility.Awaitility
import org.junit.Rule
import org.junit.Test
import java.util.UUID
import java.util.concurrent.TimeUnit
import kotlin.concurrent.thread

class SQSQueueIntegrationTest {
    private lateinit var queueReactorFactory: QueueReactorFactory

    @get:Rule
    val embeddedSQSRule = EmbeddedSQSRule {
        queueReactorFactory = QueueReactorFactory(this)
    }

    @Test
    fun `should poll messages`() {
        //given
        val queueConfig = queueConfig("myTestQueue")
        embeddedSQSRule.sqsClient.createQueue(queueConfig.queueName)

        val messagesHandler = DummyQueueMessagesHandler()
        val queueReactor = queueReactorFactory.create(queueConfig, messagesHandler)

        val dropOffQueue = SQSDropOffQueue(embeddedSQSRule.sqsClient, queueConfig.queueName)

        val messages = (0 until 5).map { message() }
        messages.forEach { dropOffQueue.put(it) }

        try {
            //when
            thread {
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
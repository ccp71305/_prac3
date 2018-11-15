package com.inttra.mercury.sqs

import com.amazonaws.services.sqs.model.Message
import com.google.inject.Guice
import com.inttra.mercury.sqs.utils.DummyMessagesHandler
import com.inttra.mercury.sqs.utils.EmbeddedSQSRule
import com.inttra.mercury.sqs.utils.SQSClientFactory
import com.inttra.mercury.sqs.utils.SocketUtils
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
            SQSClientModule(AWSConfig("http://127.0.0.1:${port}", "x")))
    private val queueReactorFactory = injector.getInstance(QueueReactorFactory::class.java)
    private val sqsClient = SQSClientFactory.create(port)

    @Test
    fun `should poll messages`() {
        //given
        val queueConfig = queueConfig("myTestQueue")
        sqsClient.createQueue(queueConfig.queueName)

        val messagesHandler = DummyMessagesHandler()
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
        }
    }

    private fun queueConfig(queueName: String): QueueConfig {
        return QueueConfig(
                queueName,
                queueName + "Dlq",
                1,
                20,
                1)
    }

    private fun message(): Message {
        return Message().withBody(UUID.randomUUID().toString())
    }
}
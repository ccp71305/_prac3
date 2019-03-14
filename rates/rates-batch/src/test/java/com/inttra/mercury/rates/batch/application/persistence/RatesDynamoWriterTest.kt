package com.inttra.mercury.rates.batch.application.persistence


import com.inttra.atlantida.queue.PickUpQueue
import com.inttra.atlantida.queue.SimpleQueueMessage
import com.inttra.mercury.rates.batch.infrastructure.appianway.TxTracking
import com.inttra.mercury.rates.commons.application.persistence.QueueCommand
import com.inttra.mercury.rates.commons.application.persistence.QueueCommandHandler
import io.dropwizard.jackson.Jackson
import org.junit.Test
import org.mockito.ArgumentMatchers.any
import org.mockito.BDDMockito.given
import org.mockito.Mockito
import org.mockito.Mockito.mock
import org.mockito.Mockito.verify
import java.lang.RuntimeException

class RatesDynamoWriterTest {
    private val txTracking: TxTracking = Mockito.mock(TxTracking::class.java)

    @Test
    fun shouldHandleCommandMessages() {
        //given
        val queueCommandHandler = mock(QueueCommandHandler::class.java)
        val messageQueue = mock(PickUpQueue::class.java)
        val writer = RatesDynamoWriter(OBJECT_MAPPER, queueCommandHandler, txTracking)
        val command = """
                {
                    "projections": {
                        "rates-batch-command": "{\"@type\":\"CanonicalRateSaveCommand\",\"canonicalRate\": {\"hashKey\": \"key\"}}"
                    }
                }
                """

        //when
        writer.onMessagesPolled(messageQueue, listOf(
                SimpleQueueMessage.builder()
                        .body(command)
                        .receiptHandle("receipt")
                        .build()
        ))

        //then
        verify(queueCommandHandler).onCanonicalRateSaveCommand(any(QueueCommand.CanonicalRateSaveCommand::class.java))
        verify(messageQueue).ack("receipt")
    }

    @Test
    fun shouldFailCommandMessagesProcessingOnException() {
        //given
        val queueCommandHandler = mock(QueueCommandHandler::class.java)
        given(queueCommandHandler.onCanonicalRateSaveCommand(any())).willThrow(RuntimeException::class.java)
        val messageQueue = mock(PickUpQueue::class.java)
        val writer = RatesDynamoWriter(OBJECT_MAPPER, queueCommandHandler, txTracking)
        val command = """
                {
                    "projections": {
                        "rates-batch-command": "{\"@type\":\"CanonicalRateSaveCommand\",\"canonicalRate\": {\"hashKey\": \"key\"}}"
                    }
                }
                """

        //when
        writer.onMessagesPolled(messageQueue, listOf(
                SimpleQueueMessage.builder()
                        .body(command)
                        .receiptHandle("receipt")
                        .build()
        ))

        //then
        verify(queueCommandHandler).onCanonicalRateSaveCommand(any(QueueCommand.CanonicalRateSaveCommand::class.java))
        Mockito.verifyZeroInteractions(messageQueue)
    }


    @Test
    fun shouldProceedWithNextMessageOnException() {
        //given
        val queueCommandHandler = mock(QueueCommandHandler::class.java)
        val messageQueue = mock(PickUpQueue::class.java)
        val writer = RatesDynamoWriter(OBJECT_MAPPER, queueCommandHandler, txTracking)
        val invalidCommand = "{}"
        val command = """
                {
                    "projections": {
                        "rates-batch-command": "{\"@type\":\"CanonicalRateSaveCommand\",\"canonicalRate\": {\"hashKey\": \"key\"}}"
                    }
                }
                """

        //when
        writer.onMessagesPolled(messageQueue, listOf(
                SimpleQueueMessage.builder()
                        .body(invalidCommand)
                        .receiptHandle("receipt1")
                        .build(),
                SimpleQueueMessage.builder()
                        .body(command)
                        .receiptHandle("receipt2")
                        .build()
        ))

        //then
        verify(queueCommandHandler).onCanonicalRateSaveCommand(any(QueueCommand.CanonicalRateSaveCommand::class.java))
        verify(messageQueue).ack("receipt2")
    }

    companion object {
        private val OBJECT_MAPPER = Jackson.newObjectMapper()
    }
}
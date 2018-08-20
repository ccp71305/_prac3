package com.inttra.mercury.rates.application.persistence


import com.amazonaws.services.sqs.model.Message
import com.fasterxml.jackson.databind.ObjectMapper
import com.inttra.mercury.rates.bb.functions.fromJson
import com.inttra.mercury.rates.infrastructure.MessageQueue
import io.dropwizard.jackson.Jackson
import org.junit.Test
import org.mockito.ArgumentMatchers.any
import org.mockito.BDDMockito.given
import org.mockito.BDDMockito.verifyZeroInteractions
import org.mockito.Mockito

import java.util.Collections

import org.mockito.Mockito.mock
import org.mockito.Mockito.verify

class RatesDynamoWriterTest {

    @Test
    fun shouldHandleCommandMessages() {
        //given
        val queueCommandHandler = mock(QueueCommandHandler::class.java)
        val messageQueue = mock(MessageQueue::class.java)
        val writer = RatesDynamoWriter(OBJECT_MAPPER, queueCommandHandler)
        val command = """
                {
                    "@type": "CanonicalRateSaveCommand",
                    "canonicalRate": {
                        "hashKey": "key"
                    }
                }
                """

        //when
        writer.onMessagesPolled(messageQueue, listOf(
                Message().withBody(command).withReceiptHandle("receipt")
        ))

        //then
        verify(queueCommandHandler).onCanonicalRateSaveCommand(any(QueueCommand.CanonicalRateSaveCommand::class.java))
        verify(messageQueue).ack("receipt")
    }

    @Test
    fun shouldFailCommandMessagesProcessingOnException() {
        //given
        val queueCommandHandler = mock(QueueCommandHandler::class.java)
        given(queueCommandHandler.onCanonicalRateSaveCommand(any())).willThrow(RuntimeException())
        val messageQueue = mock(MessageQueue::class.java)
        val writer = RatesDynamoWriter(OBJECT_MAPPER, queueCommandHandler)
        val command = """
                {
                    "@type": "CanonicalRateSaveCommand",
                    "canonicalRate": {
                        "hashKey": "key"
                    }
                }
                """

        //when
        writer.onMessagesPolled(messageQueue, listOf(
                Message().withBody(command).withReceiptHandle("receipt")
        ))

        //then
        verify(queueCommandHandler).onCanonicalRateSaveCommand(any(QueueCommand.CanonicalRateSaveCommand::class.java))
        Mockito.verifyZeroInteractions(messageQueue)
    }


    @Test
    fun shouldProceedWithNextMessageOnException() {
        //given
        val queueCommandHandler = mock(QueueCommandHandler::class.java)
        val messageQueue = mock(MessageQueue::class.java)
        val writer = RatesDynamoWriter(OBJECT_MAPPER, queueCommandHandler)
        val invalidCommand = "{}"
        val command = """
                {
                    "@type": "CanonicalRateSaveCommand",
                    "canonicalRate": {
                        "hashKey": "key"
                    }
                }
                """

        //when
        writer.onMessagesPolled(messageQueue, listOf(
                Message().withBody(invalidCommand).withReceiptHandle("receipt1"),
                Message().withBody(command).withReceiptHandle("receipt2")
        ))

        //then
        verify(queueCommandHandler).onCanonicalRateSaveCommand(any(QueueCommand.CanonicalRateSaveCommand::class.java))
        verify(messageQueue).ack("receipt2")
    }

    companion object {
        private val OBJECT_MAPPER = Jackson.newObjectMapper()
    }
}
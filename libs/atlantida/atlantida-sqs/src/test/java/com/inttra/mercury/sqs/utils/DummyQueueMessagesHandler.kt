package com.inttra.mercury.sqs.utils

import com.inttra.atlantida.sqs.PickUpQueue
import com.inttra.atlantida.sqs.QueueMessage
import com.inttra.atlantida.sqs.QueueMessagesHandler

class DummyQueueMessagesHandler : QueueMessagesHandler {
    private val receivedMessages = mutableListOf<QueueMessage>()

    override fun onMessagesPolled(sourceQueue: PickUpQueue?, messages: MutableList<QueueMessage>?) {
        receivedMessages.addAll(messages!!)
        messages.forEach { sourceQueue!!.ack(it.receiptHandle) }
    }

    fun receivedMessages(): List<QueueMessage> {
        return receivedMessages
    }
}
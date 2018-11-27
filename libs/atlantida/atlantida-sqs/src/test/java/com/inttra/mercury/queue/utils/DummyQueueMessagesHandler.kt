package com.inttra.mercury.queue.utils

import com.inttra.atlantida.queue.PickUpQueue
import com.inttra.atlantida.queue.QueueMessage
import com.inttra.atlantida.queue.QueueMessagesHandler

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
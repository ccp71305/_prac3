package com.inttra.mercury.sqs.utils

import com.amazonaws.services.sqs.model.Message
import com.inttra.mercury.sqs.MessagesHandler
import com.inttra.mercury.sqs.PickUpQueue

class DummyMessagesHandler: MessagesHandler {
    private val receivedMessages = mutableListOf<Message>()

    override fun onMessagesPolled(sourceQueue: PickUpQueue?, messages: MutableList<Message>?) {
        receivedMessages.addAll(messages!!)
        messages.forEach { sourceQueue!!.ack(it.receiptHandle) }
    }

    fun receivedMessages(): List<Message> {
        return receivedMessages
    }
}
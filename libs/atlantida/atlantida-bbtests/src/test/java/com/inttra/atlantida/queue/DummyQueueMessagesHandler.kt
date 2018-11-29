package com.inttra.atlantida.queue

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
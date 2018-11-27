package com.inttra.atlantida.sqs;

public interface DropOffQueue {
    void put(QueueMessage message);
}

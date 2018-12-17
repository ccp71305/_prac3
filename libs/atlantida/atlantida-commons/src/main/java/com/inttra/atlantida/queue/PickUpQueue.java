package com.inttra.atlantida.queue;

import java.util.List;

public interface PickUpQueue {
    List<QueueMessage> poll() throws Exception;

    void ack(String receiptHandle);
}

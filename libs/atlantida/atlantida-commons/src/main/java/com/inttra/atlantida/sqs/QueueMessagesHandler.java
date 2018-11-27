package com.inttra.atlantida.sqs;

import java.util.List;

public interface QueueMessagesHandler {
    void onMessagesPolled(PickUpQueue sourceQueue, List<QueueMessage> messages);
}

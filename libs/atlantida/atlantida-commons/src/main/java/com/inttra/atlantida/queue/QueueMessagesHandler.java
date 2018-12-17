package com.inttra.atlantida.queue;

import java.util.List;

public interface QueueMessagesHandler {
    void onMessagesPolled(PickUpQueue sourceQueue, List<QueueMessage> messages);
}

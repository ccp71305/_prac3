package com.inttra.mercury.cfast.batch.application;

import com.inttra.atlantida.queue.PickUpQueue;
import com.inttra.atlantida.queue.QueueMessage;
import com.inttra.atlantida.queue.QueueMessagesHandler;

import java.util.List;

public class CfastBatchFileDispatcher implements QueueMessagesHandler {
    @Override
    public void onMessagesPolled(PickUpQueue sourceQueue, List<QueueMessage> messages) {

    }
}

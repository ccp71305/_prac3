package com.inttra.mercury.cfast.batch.application;

import com.inttra.atlantida.sqs.PickUpQueue;
import com.inttra.atlantida.sqs.QueueMessage;
import com.inttra.atlantida.sqs.QueueMessagesHandler;

import java.util.List;

public class CfastBatchFileDispatcher implements QueueMessagesHandler {
    @Override
    public void onMessagesPolled(PickUpQueue sourceQueue, List<QueueMessage> messages) {

    }
}

package com.inttra.mercury.watermill.commons.threaddispatcher;

import com.google.inject.Singleton;
import com.inttra.mercury.watermill.commons.task.Task;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

/**
 * AsyncDispatcher is a Dispatcher implementation
 */

@Slf4j
@Singleton
public class AsyncDispatcher implements Dispatcher {
    private final Task watermillPubTask;
    private final int maxNumberOfMsgs;

    public AsyncDispatcher(Task watermillPubTask, int maxNumberOfMsgs) {
        this.watermillPubTask = watermillPubTask;
        this.maxNumberOfMsgs = maxNumberOfMsgs;
    }

    public int getIdleThreadCount() {
        return maxNumberOfMsgs;
    }

    @Override
    public void submit(List<com.amazonaws.services.sqs.model.Message> messages, final String queueUrl) {
        watermillPubTask.execute(messages, queueUrl);
    }
}
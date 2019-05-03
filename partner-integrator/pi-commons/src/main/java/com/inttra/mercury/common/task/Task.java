package com.inttra.mercury.common.task;

import com.amazonaws.services.sqs.model.Message;

@FunctionalInterface
public interface Task {
    /**
     * process the message
     *
     * @param message
     * @param queueUrl
     */
    void execute(Message message, String queueUrl);
}

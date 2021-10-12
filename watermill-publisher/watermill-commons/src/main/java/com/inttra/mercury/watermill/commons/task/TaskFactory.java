package com.inttra.mercury.watermill.commons.task;

import com.amazonaws.services.sqs.model.Message;

@FunctionalInterface
public interface TaskFactory {
    Task getTask(Message message);
}

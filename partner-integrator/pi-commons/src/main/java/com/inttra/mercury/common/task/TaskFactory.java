package com.inttra.mercury.common.task;

import com.amazonaws.services.sqs.model.Message;

@FunctionalInterface
public interface TaskFactory {
    Task getTask(Message message);
}

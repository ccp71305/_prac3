package com.inttra.mercury.watermill.commons.task;

import com.amazonaws.services.sqs.model.Message;

import java.util.List;

@FunctionalInterface
public interface Task {
    void execute(List<Message> messages, String queueUrl);
}

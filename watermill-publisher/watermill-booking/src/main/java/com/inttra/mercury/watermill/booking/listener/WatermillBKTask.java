package com.inttra.mercury.watermill.booking.listener;

import com.amazonaws.services.sqs.model.Message;
import com.google.inject.Inject;
import com.inttra.mercury.watermill.commons.task.Task;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Slf4j
public class WatermillBKTask implements Task {
    @Inject
    public WatermillBKTask() {
    }

    @Override
    public void execute(List<Message> messages, String queueUrl) {
        log.info("Messages :" + messages);
    }
}

package com.inttra.mercury.oceanschedules.process.outbound;

import com.amazonaws.services.sqs.model.Message;

import java.util.List;

/**
 *
 */
public class ScheduleProcessorTask {

    public boolean process(List<Message> messages) {
        return true;
    }
}

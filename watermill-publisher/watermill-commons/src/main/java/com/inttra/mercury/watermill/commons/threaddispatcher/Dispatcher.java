package com.inttra.mercury.watermill.commons.threaddispatcher;

import com.amazonaws.services.sqs.model.Message;

import java.util.List;

/**
 * The listener interface for processing messages
 */
public interface Dispatcher {
    /**
     * Get free thread count
     */
    int getIdleThreadCount();

    /**
     * submit the list of messages from processing
     *
     * @param messages list of SQS messages
     * @param queueUrl url of the Queue
     */
    void submit(List<Message> messages, String queueUrl);

}

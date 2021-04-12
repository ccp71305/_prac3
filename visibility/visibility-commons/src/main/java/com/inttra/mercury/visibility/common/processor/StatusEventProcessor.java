package com.inttra.mercury.visibility.common.processor;

import com.amazonaws.services.sqs.model.Message;
import com.inttra.mercury.visibility.common.processor.exception.ProcessingException;
import com.inttra.mercury.visibility.common.processor.sqs.SqsMessageHandler;

public interface StatusEventProcessor {
    SqsMessageHandler getSqsMessageHandler();

    void process(Message sqsMessage) throws ProcessingException;

    boolean isEnabled();

}

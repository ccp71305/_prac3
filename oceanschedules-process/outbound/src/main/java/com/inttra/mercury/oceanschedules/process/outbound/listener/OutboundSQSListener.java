package com.inttra.mercury.oceanschedules.process.outbound.listener;

import com.amazonaws.services.sqs.model.Message;
import com.amazonaws.services.sqs.model.ReceiveMessageRequest;
import com.inttra.mercury.oceanschedules.process.common.listener.SQSListener;
import com.inttra.mercury.oceanschedules.process.common.messaging.SQSClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.function.Consumer;

public class OutboundSQSListener extends SQSListener {

    private static final Logger logger = LoggerFactory.getLogger(OutboundSQSListener.class);

    public OutboundSQSListener(SQSClient sqs, int waitTimeSeconds, int maxNumberOfMessages,
                               String queueUrl, Consumer<List<Message>> taskProcessor, boolean exitOnEmptyQueue) {
        super(sqs, waitTimeSeconds, maxNumberOfMessages, queueUrl, taskProcessor, exitOnEmptyQueue);
    }

    @Override
    public void startup() {
        logger.info("Listener " + getClass().getName() + " starting.");
        ReceiveMessageRequest receiveMessageRequest = createRequestParams();
        try {
            pollAndExecute(receiveMessageRequest);
        } catch (Exception ex) {
            logger.error("Exception in SQS Listener :", ex);
        }
        logger.info("Listener " + getClass().getName() + " has been shut down.");
    }
}

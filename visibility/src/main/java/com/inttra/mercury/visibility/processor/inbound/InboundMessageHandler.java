package com.inttra.mercury.visibility.processor.inbound;

import com.amazonaws.services.sqs.model.Message;
import com.inttra.mercury.messaging.sqs.SQSClient;
import com.inttra.mercury.visibility.config.SQSConfig;
import com.inttra.mercury.visibility.config.ThreadPoolConfig;
import com.inttra.mercury.visibility.processor.threading.BoundedThreadPool;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import java.util.List;

@Slf4j
public class InboundMessageHandler {
    private final SQSClient sqsClient;
    private final InboundProcessor inboundProcessor;
    private final SQSConfig sqsConfig;
    private final BoundedThreadPool threadPool;
    private boolean notStopped = true;

    @Inject
    public InboundMessageHandler(SQSClient sqsClient,
                                 InboundProcessor inboundProcessor,
                                 SQSConfig sqsConfig,
                                 ThreadPoolConfig threadPoolConfig) {
        this.sqsClient = sqsClient;
        this.inboundProcessor = inboundProcessor;
        this.sqsConfig = sqsConfig;
        threadPool = new BoundedThreadPool(threadPoolConfig.getThreads(), threadPoolConfig.getMaximumTasks());
    }

    public void stop() {
        this.notStopped = false;
        threadPool.shutdownAndAwaitTermination();
    }

    public boolean isStopped() {
        return !notStopped;
    }

    public void start() {
        int i = 0;
        // loop until stopped
        while (notStopped) {
            if (threadPool.getRemainingTasks() > 0) {
                // get list of messages from SQS, up to 10 per request
                for (Message message : getMessages()) {
                    if (notStopped) {
                        threadPool.execute(createTask(message));
                    } else {
                        break;
                    }
                }
            }
        }
    }

    // Get messages from SQS, can be more than 1 per request
    private List<Message> getMessages() {
        return sqsClient.receiveMessage(
                sqsConfig.getInputUrl(),
                sqsConfig.getMessagesPerRead(),
                sqsConfig.getWaitInSeconds()
        );
    }

    // Create runnable task
    private Runnable createTask(Message sqsMessage) {
        return new Runnable() {
            @Override
            public void run() {
                long start = System.currentTimeMillis();
                log.debug("{} - Processing message", sqsMessage.getReceiptHandle());
                // process SQS message
                inboundProcessor.process(sqsMessage);

                // if successful (no exceptions thrown) delete message from SQS
                log.debug("{} - Deleting message", sqsMessage.getReceiptHandle());
                sqsClient.deleteMessage(sqsConfig.getInputUrl(), sqsMessage.getReceiptHandle());

                log.debug("{} - Completed task in {} ms", sqsMessage.getReceiptHandle(), (System.currentTimeMillis() - start));
            }
        };
    }

}

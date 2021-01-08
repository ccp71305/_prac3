package com.inttra.mercury.visibility.processor.inbound.sqs;

import com.amazonaws.AbortedException;
import com.amazonaws.services.sqs.model.Message;
import com.google.inject.Inject;
import com.inttra.mercury.messaging.sqs.SQSClient;
import com.inttra.mercury.visibility.config.SQSConfig;
import com.inttra.mercury.visibility.config.ThreadPoolConfig;
import com.inttra.mercury.visibility.processor.threading.BoundedThreadPool;
import io.dropwizard.lifecycle.Managed;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Slf4j
public abstract class SqsMessageHandler implements Managed {
    private final SQSClient sqsClient;
    private final SQSConfig sqsConfig;
    private final BoundedThreadPool threadPool;
    private volatile boolean notStopped = true;

    @Inject
    public SqsMessageHandler(SQSClient sqsClient,
                             SQSConfig sqsConfig,
                             ThreadPoolConfig threadPoolConfig) {
        this.sqsClient = sqsClient;
        this.sqsConfig = sqsConfig;
        threadPool = new BoundedThreadPool(threadPoolConfig.getThreads(), threadPoolConfig.getMaximumTasks());
    }

    /**
     * Stop reading new messages from SQS
     * and cancel any queued messages
     */
    @Override
    public void stop() throws Exception {
        this.notStopped = false;
        threadPool.shutdownAndAwaitTermination();
    }

    /**
     * See if this handler has stopped
     * true - Handler has been requested to stop
     * false - Handler is still active
     * @return boolean
     */
    public boolean isStopped() {
        return !notStopped;
    }

    /**
     * Start reading messages from SQS (up to 10 per request)
     * Each message will be processed by an available thread in a ThreadPool
     * When threads are not available, messages will be queued, up to defined limit (@see ThreadPoolConfig)
     * If queue limit is reached before threads are available, processing will be blocked
     */
    @Override
    public void start() throws Exception {
        // loop until stopped
        while (notStopped) {
            try {
                // If queue limit is reached, then do no work
                // If queue limit is not reached, then add work
                if (threadPool.getRemainingTasks() > 0) {
                    // get list of messages from SQS, up to 10 per request
                    for (Message message : getMessages()) {
                        // if handler is still running, add work
                        if (notStopped) {
                            threadPool.execute(createTask(message));
                        } else {
                            break;
                        }
                    }
                }
            } catch (AbortedException abortedException) {
                log.error("Abort Exception received in SQS Message Handler", abortedException);
                stop();
                Thread.currentThread().interrupt();
            } catch (Exception exception) {
                log.error("Exception occurred in SQS Message Handler", exception);
            }
        }
    }

    // Get messages from SQS
    private List<Message> getMessages() {
        return sqsClient.receiveMessage(
                sqsConfig.getInputUrl(),
                sqsConfig.getMessagesPerRead(),
                sqsConfig.getWaitInSeconds()
        );
    }

    // Create runnable worker task
    private Runnable createTask(Message sqsMessage) {
        return new Runnable() {
            @Override
            public void run() {
                long start = System.currentTimeMillis();

                try {
                    // process SQS message
                    log.debug("{} - Processing message", sqsMessage.getReceiptHandle());
                    process(sqsMessage);

                } catch (Exception e) {
                    log.debug("{} - Message failed", sqsMessage.getReceiptHandle());
                    sqsClient.sendMessage(sqsConfig.getInputUrlDlq(), sqsMessage.getBody());

                } finally {
                    // if successful (no exceptions thrown) delete message from SQS
                    log.debug("{} - Deleting message", sqsMessage.getReceiptHandle());
                    sqsClient.deleteMessage(sqsConfig.getInputUrl(), sqsMessage.getReceiptHandle());
                }

                log.debug("{} - Completed task in {} ms", sqsMessage.getReceiptHandle(), (System.currentTimeMillis() - start));
            }
        };
    }

    // actual work goes here
    public abstract void process(Message sqsMessage) throws Exception;
}


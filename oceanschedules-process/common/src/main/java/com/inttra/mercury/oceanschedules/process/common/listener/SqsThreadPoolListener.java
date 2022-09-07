package com.inttra.mercury.oceanschedules.process.common.listener;

import com.amazonaws.AbortedException;
import com.amazonaws.services.sqs.model.Message;
import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.process.common.messaging.SQSClient;
import com.inttra.mercury.oceanschedules.process.common.listener.model.SQSConfig;
import com.inttra.mercury.oceanschedules.process.common.threading.BoundedBlockingThreadPool;
import com.inttra.mercury.oceanschedules.process.common.threading.model.ThreadPoolConfig;
import io.dropwizard.lifecycle.Managed;
import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * Implements a Managed object (follows Dropwizard start/stop lifecycle)
 * This class reads SQS as defined in @see SQSConfig
 * Keep looking for new messages until SQSConfig.noMessageRetryCount is reached (or indefinitely if noMessageRetryCount <= 0)
 * For each message read, perform action defined in task (Consumer<Message>)
 * if task is successful, then SQS message is deleted. If not, it is moved to DLQ
 * Tasks are added to bounded thread pool. If thread pool limit is reached, then block until there are free threads.
 */
@Slf4j
public class SqsThreadPoolListener implements Managed {
    public static final String DO_NOT_DELETE_KEY = "DO_NOT_DELETE";
    public static final String DO_NO_SEND_TO_DLQ_KEY = "DO_NO_SEND_TO_DLQ_KEY";
    protected final SQSClient sqsClient;
    protected final SQSConfig sqsConfig;
    protected final BoundedBlockingThreadPool threadPool;
    protected final Consumer<Message> task;
    protected volatile boolean stopped = false;

    /**
     * Creates a Managed object, the reads SQS for messages.
     * Keeps reading SQS until SQSConfig.noMessageRetryCount is reached (or indefinitely if noMessageRetryCount <= 0)
     * Performs action defined in task
     * if task is successful, then SQS message is deleted. If not, it is moved to DLQ
     * Tasks are added to bounded thread pool. If thread pool limit is reached, then block until there are free threads.
     * @param sqsClient - AWS SQS Client
     * @param sqsConfig - SQS/DLQ configuration
     * @param threadPoolConfig - Bounded thread pool configuration
     * @param task - Action to be performed on each SQS message
     */
    @Inject
    public SqsThreadPoolListener(SQSClient sqsClient,
                                 SQSConfig sqsConfig,
                                 ThreadPoolConfig threadPoolConfig,
                                 Consumer<Message> task) {
        this.sqsClient = sqsClient;
        this.sqsConfig = sqsConfig;
        this.task = task;
        this.threadPool = new BoundedBlockingThreadPool(threadPoolConfig);
    }

    /**
     * Stop reading new messages from SQS
     * and cancel any queued messages
     */
    @Override
    public void stop() {
        this.stopped = true;
        threadPool.shutdownAndAwaitTermination();
    }

    /**
     * See if this listener is running (not stopped)
     * true - Listener is still active
     * false - Listener has been requested to stop
     * @return boolean
     */
    public boolean isRunning() {
        return !stopped && !Thread.currentThread().isInterrupted();
    }

    /**
     * Start reading messages from SQS (up to 10 per request)
     * Each message will be processed by an available thread in a BoundedThreadPool
     * When threads are not available, messages will be queued, up to defined limit (@see ThreadPoolConfig)
     * If queue limit is reached before threads are available, processing will be blocked
     */
    @Override
    public void start() {
        int noMessageRetry = 0;

        // loop until stopped or interrupted
        while (isRunning()) {
            try {
                // If queue limit is reached, then do no work
                // If queue limit is not reached, then add work
                if (threadPool.getRemainingTasks() > 0) {
                    // get list of messages from SQS, up to 10 per request
                    List<Message> messages = getMessages();

                    // When no messages are found in SQS
                    // Either limit the number of times no messages can be found
                    // or continue trying indefinitely
                    if (messages.isEmpty()) {
                        if (sqsConfig.getNoMessageRetryCount() > 0) {
                            if (++noMessageRetry <= sqsConfig.getNoMessageRetryCount()) {
                                log.info("No messages found in SQS {}. Waiting {} s, then retry. Attempt {}", sqsConfig.getUrl(), sqsConfig.getNoMessageWaitIntervalInSeconds(), noMessageRetry);
                                try {
                                    Thread.sleep(sqsConfig.getNoMessageWaitIntervalInSeconds() * 1000L);
                                } catch (InterruptedException ie) {
                                    log.warn("Interrupt requested while waiting for new messages");
                                    Thread.currentThread().interrupt();
                                    stop();
                                    break;
                                }
                            } else {
                                log.info("Exhausted all retry attempts for No message retry attempts. Exiting now");
                                log.info("Waiting for all processing to complete");
                                while (isRunning() && threadPool.getTaskLimit() != threadPool.getRemainingTasks()) {
                                    try {
                                        Thread.sleep(sqsConfig.getNoMessageWaitIntervalInSeconds() * 1000L);
                                    } catch (InterruptedException ie) {
                                        log.warn("Interrupt requested while waiting for running messages to complete");
                                        Thread.currentThread().interrupt();
                                        break;
                                    }
                                }
                                stop();
                                break;
                            }
                        }
                    } else {
                        noMessageRetry = 0;
                    }
                    for (Message message : messages) {
                        // if handler is still running, add work
                        if (isRunning()) {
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
                log.error("Exception occurred in SQS Message Handler, continue to next message", exception);
            }
        }
        //Ensure thread pool is terminated
        stop();
    }

    // Get messages from SQS
    protected List<Message> getMessages() {
        return sqsClient.receiveMessage(
                sqsConfig.getUrl(),
                sqsConfig.getMessagesPerRead(),
                sqsConfig.getWaitInSeconds()
        );
    }

    // Create runnable worker task
    protected Runnable createTask(Message sqsMessage) {
        return new Runnable() {
            @Override
            public void run() {
                long start = System.currentTimeMillis();
                try {
                    // process SQS message
                    log.debug("Processing SQS Message: {}", sqsMessage.getMessageId());
                    task.accept(sqsMessage);
                    log.debug("Successfully processed SQS Message: {}", sqsMessage.getMessageId());
                } catch (Exception e) {
                    taskExceptionHandler(sqsMessage, e);
                } finally {
                    taskFinallyHandler(sqsMessage);
                }
                log.debug("Completed SQS message {}, in {} s", sqsMessage.getMessageId(), ((System.currentTimeMillis() - start))/1000.0);
            }
        };
    }

    public void setDoNotDelete(Message sqsMessage) {
        Map<String, String> attributes = Objects.requireNonNullElse(sqsMessage.getAttributes(),
                new HashMap<>());
        attributes.put(DO_NOT_DELETE_KEY, Boolean.TRUE.toString());
        sqsMessage.setAttributes(attributes);
    }

    public void setDoNoSendToDlqKey(Message sqsMessage) {
        Map<String, String> attributes = Objects.requireNonNullElse(sqsMessage.getAttributes(),
                new HashMap<>());
        attributes.put(DO_NO_SEND_TO_DLQ_KEY, Boolean.TRUE.toString());
        sqsMessage.setAttributes(attributes);
    }

    protected void taskExceptionHandler(Message sqsMessage, Exception exception) {
        try {
            if (sqsMessage.getAttributes() != null &&
                    Boolean.parseBoolean(sqsMessage.getAttributes().get(DO_NO_SEND_TO_DLQ_KEY))) {
                log.info("Skipping DLQ for SQS Message: {}", sqsMessage.getMessageId());
            } else {
                log.info("Moving SQS Message: {} to DLQ {}", sqsMessage.getMessageId(), sqsConfig.getDlqUrl());
                sqsClient.sendMessage(sqsConfig.getDlqUrl(), sqsMessage.getBody());
            }
        } catch (Exception e) {
            log.error("Could not send SQS Message {} to DLQ SQS {}", sqsMessage.getMessageId(), sqsConfig.getDlqUrl(), e);
        }
    }

    protected void taskFinallyHandler(Message sqsMessage) {
        try {
            if (sqsMessage.getAttributes() != null &&
                    Boolean.parseBoolean(sqsMessage.getAttributes().get(DO_NOT_DELETE_KEY))) {
                log.debug("Skipping delete for SQS Message: {}", sqsMessage.getMessageId());
            } else {
                // if successful (no exceptions thrown) delete message from SQS
                log.debug("Deleting SQS Message: {}", sqsMessage.getMessageId());
                sqsClient.deleteMessage(sqsConfig.getUrl(), sqsMessage.getReceiptHandle());
            }
        } catch (Exception e) {
            log.error("Could not delete SQS Message {} from SQS {}", sqsMessage.getMessageId(), sqsConfig.getUrl(), e);
        }
    }
}


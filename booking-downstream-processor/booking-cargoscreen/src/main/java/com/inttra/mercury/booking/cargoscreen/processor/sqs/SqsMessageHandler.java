package com.inttra.mercury.booking.cargoscreen.processor.sqs;

import com.amazonaws.AbortedException;
import com.amazonaws.services.sqs.model.Message;
import com.google.inject.Inject;
import com.inttra.mercury.booking.cargoscreen.config.SQSConfig;
import com.inttra.mercury.booking.cargoscreen.config.ThreadPoolConfig;
import com.inttra.mercury.booking.cargoscreen.processor.threading.BoundedThreadPool;
import com.inttra.mercury.messaging.sqs.SQSClient;
import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;

@Slf4j
public class SqsMessageHandler {
    public static final String DO_NOT_DELETE_KEY = "DO_NOT_DELETE";
    public static final String DO_NO_SEND_TO_DLQ_KEY = "DO_NO_SEND_TO_DLQ_KEY";
    protected final SQSClient sqsClient;
    protected final SQSConfig sqsConfig;
    protected final BoundedThreadPool threadPool;
    protected final Consumer<Message> task;
    protected volatile boolean notStopped = true;

    @Inject
    public SqsMessageHandler(SQSClient sqsClient,
                             SQSConfig sqsConfig,
                             ThreadPoolConfig threadPoolConfig,
                             Consumer<Message> task) {
        this.sqsClient = sqsClient;
        this.sqsConfig = sqsConfig;
        this.task = task;
        this.threadPool = new BoundedThreadPool(threadPoolConfig.getThreads(), threadPoolConfig.getMaximumTasks());
    }

    /**
     * Stop reading new messages from SQS
     * and cancel any queued messages
     */
    public void stop() {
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
    public void start() {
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
                log.error("Exception occurred in SQS Message Handler, continue to next message", exception);
            }
        }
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
                log.debug("Skipping DLQ for SQS Message: {}", sqsMessage.getMessageId());
            } else {
                log.error("Moving SQS Message: {} to DLQ {}", sqsMessage.getMessageId(), sqsConfig.getDlqUrl());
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


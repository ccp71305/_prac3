package com.inttra.mercury.common.threaddispatcher;

import com.amazonaws.services.sqs.model.Message;
import com.google.inject.Singleton;
import com.inttra.mercury.common.task.Task;
import com.inttra.mercury.common.task.TaskFactory;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Semaphore;

/**
 * AsyncDispatcher is a Dispatcher implementation
 */

@Slf4j
@Singleton
public class AsyncDispatcher implements Dispatcher {
    private final ExecutorService executor;
    private final TaskFactory taskFactory;
    private final Semaphore semaphore;

    /**
     * AsyncDispatcher constructor
     *
     * @param taskFactory   Factory which provides the task for execution
     * @param workerThreads Number of worker threads.
     */
    public AsyncDispatcher(TaskFactory taskFactory, int workerThreads) {
        this.taskFactory = taskFactory;
        executor = Executors.newFixedThreadPool(workerThreads);
        semaphore = new Semaphore(workerThreads);
    }

    void execute(TaskMessage taskMessage) throws Exception {
        semaphore.acquire();
        CompletableFuture.runAsync(() -> work(taskMessage.getMessage(), taskMessage.getUrl()), executor);
    }

    void work(Message message, String queueName) {
        try {
            log.debug("Got message id ->" + message.getMessageId());
            log.debug("Body :" + message.getBody());
            Task task = taskFactory.getTask(message);
            task.execute(message, queueName);
        } catch (Exception e) {
            log.error("Exception in AsyncDispatcher-work", e);
        } finally {
            semaphore.release();
        }
    }

    /**
     * Get free thread available in the pool
     */
    public int getIdleThreadCount() {
        return semaphore.availablePermits();
    }

    /**
     * Submit the list of messages from processing
     *
     * @param messages list of SQS messages
     * @param queueUrl url of the Queue, The messages are deleted from the queue after processing
     */

    @Override
    public void submit(List<Message> messages, final String queueUrl) {
        for (Message message : messages) {
            try {
                execute(new TaskMessage(message, queueUrl));
            } catch (Exception ex) {
                log.error("Error in AsyncDispatcher-submit", ex);
            }
        }
    }
}

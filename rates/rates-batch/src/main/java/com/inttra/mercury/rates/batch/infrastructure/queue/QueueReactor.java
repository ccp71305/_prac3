package com.inttra.mercury.rates.batch.infrastructure.queue;

import com.inttra.mercury.rates.batch.infrastructure.MessageQueue;
import com.inttra.mercury.rates.batch.infrastructure.MessagesHandler;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class QueueReactor implements Runnable {
    private volatile boolean done = false;
    private final MessageQueue queue;
    private final MessagesHandler handler;

    public QueueReactor(MessageQueue queue, MessagesHandler handler) {
        this.queue = queue;
        this.handler = handler;
    }

    @Override
    public void run() {
        log.info("Started reactor for queue {}", queue);
        while (mustGoOn()) {
            try {
                while (mustGoOn()) {
                    handler.onMessagesPolled(queue, queue.poll());
                }
            } catch (InterruptedException e) {
                log.error("Reactor thread interrupted.", e);
                Thread.currentThread().interrupt();
                done = true;
            } catch (Exception e) {
                log.error("Error processing message", e);
            }
        }
        log.info("Stopped reactor for queue {}", queue);
    }

    private boolean mustGoOn() {
        return !Thread.currentThread().isInterrupted() && !done;
    }

    public void shutdown() {
        done = true;
    }
}

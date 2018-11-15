package com.inttra.mercury.sqs;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class QueueReactor implements Runnable {
    private volatile boolean done = false;
    private final PickUpQueue queue;
    private final MessagesHandler handler;

    QueueReactor(PickUpQueue queue, MessagesHandler handler) {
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

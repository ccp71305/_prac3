package com.inttra.atlantida.queue;

import com.inttra.atlantida.queue.PickUpQueue;
import com.inttra.atlantida.queue.QueueMessagesHandler;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class QueueReactor implements Runnable {
    private final PickUpQueue queue;
    private final QueueMessagesHandler handler;
    private volatile boolean done = false;
    private volatile boolean stopped = false;

    public QueueReactor(PickUpQueue queue, QueueMessagesHandler handler) {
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
        stopped = true;
        log.info("Stopped reactor for queue {}", queue);
    }

    private boolean mustGoOn() {
        return !Thread.currentThread().isInterrupted() && !done;
    }

    public void shutdown() {
        done = true;
    }

    public boolean isStopped() {
        return stopped;
    }
}

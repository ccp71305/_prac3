package com.inttra.mercury.aw.uploads.infrastructure.reactor;

import com.google.inject.Inject;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public final class Reactor<T> implements Runnable {
    private final ReactorQueue<T> queue;
    private final CommandHandler<T> commandHandler;

    private volatile boolean done = false;
    private volatile boolean stopped = false;

    @Inject
    public Reactor(ReactorQueue<T> queue, CommandHandler<T> commandHandler) {
        this.queue = queue;
        this.commandHandler = commandHandler;
    }

    @Override
    public void run() {
        log.info("Started reactor for queue {}", queue);
        while (mustGoOn()) {
            try {
                T item = queue.peek();
                commandHandler.handle(item);
                queue.ack(item);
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

    public void put(T item) {
        try {
            queue.put(item);
        } catch (InterruptedException e) {
            log.error("Could not schedule UpdateStatusCommand", e);
        }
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

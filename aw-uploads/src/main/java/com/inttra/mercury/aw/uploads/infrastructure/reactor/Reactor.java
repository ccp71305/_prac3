package com.inttra.mercury.aw.uploads.infrastructure.reactor;

import com.google.inject.Inject;
import com.inttra.mercury.aw.uploads.infrastructure.utils.Result;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class Reactor<T> implements Runnable {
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
                log.debug("Reactor is waiting for a command.");
                Result<T> itemOrError = queue.take();
                log.debug("Reactor got a command", itemOrError);
                itemOrError
                        .ifSuccess(item -> {
                            commandHandler.handle(item);
                            queue.ack(item);
                        })
                        .ifFailure(error -> {
                            log.error("Reactor thread interrupted: " + error);
                            Thread.currentThread().interrupt();
                            done = true;
                        });
            } catch (Exception e) {
                log.error("Error processing message", e);
            }
        }
        stopped = true;
        log.info("Stopped reactor for queue {}", queue);
    }

    public void put(T item) {
        Result<Void> result = queue.put(item);
        if (result.isFailure()) {
            log.error(result.getErrorString());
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

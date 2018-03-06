package com.inttra.mercury.cfast.dashboards.core;

import com.inttra.mercury.cfast.dashboards.core.events.BaseStreamEvent;
import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.atomic.AtomicBoolean;

@Slf4j
public class Reactor implements Runnable {
    private final BlockingQueue<BaseStreamEvent> eventQueue;
    private final StreamEventHandler[] eventHandlers;
    private final AtomicBoolean done = new AtomicBoolean(false);

    public Reactor(BlockingQueue<BaseStreamEvent> queue, StreamEventHandler... eventHandlers) {
        this.eventQueue = queue;
        this.eventHandlers = eventHandlers;
    }

    @Override
    public void run() {
        while (!done.get()) {
            try {
                processNextEvent(eventQueue.take());
            } catch (InterruptedException e) {
                log.error("Reactor thread interrupted.", e);
            }
        }
    }

    void processNextEvent(BaseStreamEvent event) {
        for (StreamEventHandler eventHandler : eventHandlers) {
            eventHandler.handleEvent(event);
        }
    }

    public void pushEvent(BaseStreamEvent event) {
        try {
            eventQueue.put(event);
        } catch (InterruptedException e) {
            log.error("Reactor thread interrupted.", e);
        }
    }
}

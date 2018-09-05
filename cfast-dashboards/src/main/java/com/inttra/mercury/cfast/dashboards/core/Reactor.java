package com.inttra.mercury.cfast.dashboards.core;

import com.inttra.mercury.cfast.dashboards.core.events.BaseStreamEvent;
import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.BlockingQueue;

@Slf4j
public class Reactor implements Runnable {
    private final BlockingQueue<BaseStreamEvent> eventQueue;
    private final StreamEventHandler[] eventHandlers;
    private int processedEventsCount = 0;

    public Reactor(BlockingQueue<BaseStreamEvent> queue, StreamEventHandler... eventHandlers) {
        this.eventQueue = queue;
        this.eventHandlers = eventHandlers;
    }

    @Override
    public void run() {
        while (!Thread.currentThread().isInterrupted()) {
            try {
                processNextEvent(eventQueue.take());
            } catch (InterruptedException e) {
                log.error("Reactor thread interrupted.", e);
                Thread.currentThread().interrupt();
            }
        }
    }

    void processNextEvent(BaseStreamEvent event) {
        for (StreamEventHandler eventHandler : eventHandlers) {
            eventHandler.handleEvent(event);
        }
        processedEventsCount++;
    }

    public void pushEvent(BaseStreamEvent event) {
        try {
            eventQueue.put(event);
        } catch (InterruptedException e) {
            log.error("Event publishing thread interrupted (" + Thread.currentThread().getName() + ").", e);
            Thread.currentThread().interrupt();
        }
    }

    public int getQueueSize() {
        return eventQueue.size();
    }

    public int getProcessedEventsCount() {
        return processedEventsCount;
    }
}

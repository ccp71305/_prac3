package com.inttra.mercury.aw.uploads.infrastructure.reactor;

import java.util.Set;
import java.util.concurrent.BlockingDeque;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.LinkedBlockingDeque;

public final class UniqueBlockingQueue<T> implements ReactorQueue<T> {
    private final BlockingDeque<T> queue = new LinkedBlockingDeque<>();
    private final Set<T> set = ConcurrentHashMap.newKeySet();

    @Override
    public synchronized T peek() throws InterruptedException {
        T item = queue.take();
        queue.addLast(item);
        return item;
    }

    @Override
    public synchronized void ack(T item) {
        queue.remove(item);
        set.remove(item);
    }

    @Override
    public synchronized void put(T item) throws InterruptedException {
        if (!set.contains(item)) {
            set.add(item);
            queue.put(item);
        }
    }
}

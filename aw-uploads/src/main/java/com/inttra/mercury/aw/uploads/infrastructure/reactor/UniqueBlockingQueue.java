package com.inttra.mercury.aw.uploads.infrastructure.reactor;

import com.inttra.mercury.aw.uploads.infrastructure.utils.Result;
import lombok.extern.slf4j.Slf4j;

import java.util.Set;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.LinkedBlockingQueue;

@Slf4j
public final class UniqueBlockingQueue<T> implements ReactorQueue<T> {
    private static final int JOB_QUEUE_MAX_SIZE = 1000;
    private final BlockingQueue<T> queue = new LinkedBlockingQueue<>();
    private final Set<T> set = ConcurrentHashMap.newKeySet();

    @Override
    public Result<T> take() {
        try {
            T item = queue.take();
            return Result.success(item);
        } catch (InterruptedException e) {
            log.error("Reactor queue interrupted", e);
            return Result.failure(e.getMessage());
        }
    }

    @Override
    public void ack(T item) {
        set.remove(item);
    }

    @Override
    public Result<Void> put(T item) {
        try {
            if (!set.contains(item) && set.size() < JOB_QUEUE_MAX_SIZE) {
                log.debug("Queue item of work: {}", item);
                set.add(item);
                queue.put(item);
            } else {
                log.debug("Ignore item of work ({} in queue): {}", set.size(), item);
            }
            return Result.success();
        } catch (InterruptedException e) {
            log.error("Reactor queue interrupted", e);
            return Result.failure(e.getMessage());
        }
    }
}

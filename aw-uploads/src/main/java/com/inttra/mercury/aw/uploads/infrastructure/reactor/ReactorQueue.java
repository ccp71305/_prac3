package com.inttra.mercury.aw.uploads.infrastructure.reactor;

public interface ReactorQueue<T> {
    T peek() throws InterruptedException;

    void ack(T item);

    void put(T item) throws InterruptedException;
}

package com.inttra.mercury.aw.uploads.infrastructure.reactor;

import com.inttra.mercury.aw.uploads.infrastructure.utils.Result;

public interface ReactorQueue<T> {
    Result<T> take();

    void ack(T item);

    Result<Void> put(T item);
}

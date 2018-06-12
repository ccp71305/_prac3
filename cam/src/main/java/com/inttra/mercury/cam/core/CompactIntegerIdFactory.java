package com.inttra.mercury.cam.core;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Testing purpose only
 */
public class CompactIntegerIdFactory implements IdFactory {
    private final AtomicInteger nextId = new AtomicInteger(0);
    @Override
    public String get() {
        return String.valueOf(nextId.getAndIncrement());
    }
}

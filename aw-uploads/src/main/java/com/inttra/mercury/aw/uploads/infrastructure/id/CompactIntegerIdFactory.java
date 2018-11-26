package com.inttra.mercury.aw.uploads.infrastructure.id;

import javax.inject.Singleton;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Testing purpose only
 */
@Singleton
public class CompactIntegerIdFactory implements IdFactory {
    private final AtomicInteger nextId = new AtomicInteger(0);

    @Override
    public String get() {
        return String.valueOf(nextId.getAndIncrement());
    }
}

package com.inttra.mercury.rates.commons.infrastructure.utils;

import com.inttra.mercury.rates.commons.infrastructure.UniqueIdFactory;

import javax.inject.Singleton;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Testing purpose only
 */
@Singleton
public class CompactIntegerIdFactory implements UniqueIdFactory {
    private final AtomicInteger nextId = new AtomicInteger(0);

    @Override
    public String createUniqueId() {
        return String.format("%03d", nextId.getAndIncrement());
    }
}

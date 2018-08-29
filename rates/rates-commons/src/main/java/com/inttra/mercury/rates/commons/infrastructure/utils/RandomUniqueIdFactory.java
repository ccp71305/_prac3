package com.inttra.mercury.rates.commons.infrastructure.utils;

import com.google.inject.Singleton;
import com.inttra.mercury.rates.commons.infrastructure.UniqueIdFactory;

import java.util.UUID;

@Singleton
public class RandomUniqueIdFactory implements UniqueIdFactory {

    @Override
    public String createUniqueId() {
        return UUID.randomUUID().toString();
    }
}

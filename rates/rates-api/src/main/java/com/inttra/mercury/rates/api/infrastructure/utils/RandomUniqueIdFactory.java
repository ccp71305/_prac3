package com.inttra.mercury.rates.api.infrastructure.utils;

import com.google.inject.Singleton;
import com.inttra.mercury.rates.api.infrastructure.UniqueIdFactory;

import java.util.UUID;

@Singleton
public class RandomUniqueIdFactory implements UniqueIdFactory {

    @Override
    public String createUniqueId() {
        return UUID.randomUUID().toString();
    }
}

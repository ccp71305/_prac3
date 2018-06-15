package com.inttra.mercury.cam.core;

import com.google.inject.Singleton;

import java.util.UUID;

@Singleton
public class RandomIdFactory implements IdFactory {
    @Override
    public String get() {
        return UUID.randomUUID().toString();
    }
}

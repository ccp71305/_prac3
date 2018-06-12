package com.inttra.mercury.cam.core;

import java.util.UUID;

public class RandomIdFactory implements IdFactory {
    @Override
    public String get() {
        return UUID.randomUUID().toString();
    }
}

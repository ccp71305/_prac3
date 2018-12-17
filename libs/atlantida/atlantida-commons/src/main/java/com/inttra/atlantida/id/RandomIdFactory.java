package com.inttra.atlantida.id;

import java.util.UUID;

public class RandomIdFactory implements IdFactory {
    @Override
    public String get() {
        return UUID.randomUUID().toString();
    }
}

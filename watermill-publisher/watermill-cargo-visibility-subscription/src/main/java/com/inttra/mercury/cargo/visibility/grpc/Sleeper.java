package com.inttra.mercury.cargo.visibility.grpc;

@FunctionalInterface
public interface Sleeper {
    void sleep(long millis) throws InterruptedException;
}


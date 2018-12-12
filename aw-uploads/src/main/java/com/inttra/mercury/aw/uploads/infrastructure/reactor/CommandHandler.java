package com.inttra.mercury.aw.uploads.infrastructure.reactor;

public interface CommandHandler<T> {
    void handle(T command);
}

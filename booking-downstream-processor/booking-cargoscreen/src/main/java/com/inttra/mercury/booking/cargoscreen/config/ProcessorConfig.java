package com.inttra.mercury.booking.cargoscreen.config;

public interface ProcessorConfig extends ProcessorStateConfig {
    ThreadPoolConfig getThreadPoolConfig();
    SQSConfig getInboundSqsConfig();
}

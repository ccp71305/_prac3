package com.inttra.mercury.visibility.common.config;

public interface ProcessorConfig extends ProcessorStateConfig {
    ThreadPoolConfig getThreadPoolConfig();
    SQSConfig getInboundSqsConfig();
}

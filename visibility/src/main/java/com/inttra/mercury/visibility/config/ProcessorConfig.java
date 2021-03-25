package com.inttra.mercury.visibility.config;

public interface ProcessorConfig {
    ThreadPoolConfig getThreadPoolConfig();
    SQSConfig getInboundSqsConfig();
    boolean isEnabled();
}

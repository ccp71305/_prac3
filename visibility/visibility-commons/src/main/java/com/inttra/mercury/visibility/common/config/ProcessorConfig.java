package com.inttra.mercury.visibility.common.config;

public interface ProcessorConfig {
    ThreadPoolConfig getThreadPoolConfig();
    SQSConfig getInboundSqsConfig();
    boolean isEnabled();
}

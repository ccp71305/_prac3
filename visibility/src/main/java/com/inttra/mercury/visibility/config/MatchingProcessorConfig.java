package com.inttra.mercury.visibility.config;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class MatchingProcessorConfig implements ProcessorConfig {
    private ThreadPoolConfig threadPoolConfig;
    private SQSConfig inboundSqsConfig;
    private boolean enabled = false;
    private SQSConfig pendingSqsConfig;
}

package com.inttra.mercury.visibility.pending.config;

import com.inttra.mercury.visibility.common.config.ProcessorStateConfig;
import com.inttra.mercury.visibility.common.config.SQSConfig;
import com.inttra.mercury.visibility.common.config.ThreadPoolConfig;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PendingProcessorConfig implements ProcessorStateConfig {
    private boolean enabled = false;
    private ThreadPoolConfig sqsThreadPoolConfig;
    private SQSConfig inboundSqsConfig;
    private SQSConfig outboundSqsConfig;
    private int elasticsearchRequestLimit = 50;
}

package com.inttra.mercury.visibility.outbound.config;

import com.inttra.mercury.visibility.common.config.ProcessorStateConfig;
import com.inttra.mercury.visibility.common.config.SQSConfig;
import com.inttra.mercury.visibility.common.config.ThreadPoolConfig;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OutboundProcessorConfig implements ProcessorStateConfig {
    private boolean enabled = false;
    private int executionThreads;
    private int executionIntervalInSeconds;
    private String outboundS3Bucket;
    private String outboundS3path;
    private ThreadPoolConfig sqsThreadPoolConfig;
    private SQSConfig inboundSqsConfig;
}

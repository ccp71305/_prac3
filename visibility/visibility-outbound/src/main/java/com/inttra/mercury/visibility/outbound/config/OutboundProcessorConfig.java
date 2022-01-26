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
    private String outboundS3Bucket;
    private String outboundS3path;
    private SqsProcessConfig singleTransactionSqsProcessConfig;
    private SqsProcessConfig multiTransactionSqsProcessConfig;
}

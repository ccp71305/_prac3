package com.inttra.mercury.visibility.outbound.config;

import com.inttra.mercury.visibility.common.config.SQSConfig;
import com.inttra.mercury.visibility.common.config.ThreadPoolConfig;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SqsProcessConfig {
    private ThreadPoolConfig sqsThreadPoolConfig;
    private SQSConfig sqsConfig;
}

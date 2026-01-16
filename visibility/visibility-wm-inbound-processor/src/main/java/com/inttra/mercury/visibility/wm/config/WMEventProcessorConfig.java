package com.inttra.mercury.visibility.wm.config;

import com.inttra.mercury.visibility.common.config.ProcessorConfig;
import com.inttra.mercury.visibility.common.config.SQSConfig;
import com.inttra.mercury.visibility.common.config.ThreadPoolConfig;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class WMEventProcessorConfig implements ProcessorConfig {
    private ThreadPoolConfig threadPoolConfig;
    private SQSConfig inboundSqsConfig;
    private boolean enabled = false;
    private String componentName;
}

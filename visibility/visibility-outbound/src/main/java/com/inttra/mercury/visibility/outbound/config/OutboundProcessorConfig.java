package com.inttra.mercury.visibility.outbound.config;

import com.inttra.mercury.visibility.common.config.ProcessorStateConfig;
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
}

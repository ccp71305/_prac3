package com.inttra.mercury.visibility.inbound.config;

import com.inttra.mercury.visibility.common.config.VisibilityApplicationConfig;

public class VisibilityInboundApplicationConfig extends VisibilityApplicationConfig {

    private InboundProcessorConfig inboundProcessorConfig;

    public InboundProcessorConfig getInboundProcessorConfig() {
        return this.inboundProcessorConfig;
    }

    public void setInboundProcessorConfig(InboundProcessorConfig inboundProcessorConfig) {
        this.inboundProcessorConfig = inboundProcessorConfig;
    }
}

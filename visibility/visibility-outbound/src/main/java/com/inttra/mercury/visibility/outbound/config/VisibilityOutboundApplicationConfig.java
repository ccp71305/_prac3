package com.inttra.mercury.visibility.outbound.config;

import com.inttra.mercury.visibility.common.config.VisibilityApplicationConfig;

public class VisibilityOutboundApplicationConfig extends VisibilityApplicationConfig{

    private OutboundProcessorConfig outboundProcessorConfig;
    public OutboundProcessorConfig getOutboundProcessorConfig() {
        return this.outboundProcessorConfig;
    }
    public void setOutboundProcessorConfig(OutboundProcessorConfig outboundProcessorConfig) {
        this.outboundProcessorConfig = outboundProcessorConfig;
    }
}

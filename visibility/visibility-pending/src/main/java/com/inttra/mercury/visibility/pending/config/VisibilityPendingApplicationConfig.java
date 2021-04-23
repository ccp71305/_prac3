package com.inttra.mercury.visibility.pending.config;

import com.inttra.mercury.visibility.common.config.VisibilityApplicationConfig;

public class VisibilityPendingApplicationConfig extends VisibilityApplicationConfig{

    private PendingProcessorConfig outboundProcessorConfig;
    public PendingProcessorConfig getOutboundProcessorConfig() {
        return this.outboundProcessorConfig;
    }
    public void setOutboundProcessorConfig(PendingProcessorConfig outboundProcessorConfig) {
        this.outboundProcessorConfig = outboundProcessorConfig;
    }
}

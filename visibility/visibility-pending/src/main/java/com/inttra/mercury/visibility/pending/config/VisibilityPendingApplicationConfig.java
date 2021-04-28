package com.inttra.mercury.visibility.pending.config;

import com.inttra.mercury.visibility.common.config.VisibilityApplicationConfig;

public class VisibilityPendingApplicationConfig extends VisibilityApplicationConfig{

    private PendingProcessorConfig pendingProcessorConfig;
    public PendingProcessorConfig getPendingProcessorConfig() {
        return this.pendingProcessorConfig;
    }
    public void setPendingProcessorConfig(PendingProcessorConfig pendingProcessorConfig) {
        this.pendingProcessorConfig = pendingProcessorConfig;
    }
}

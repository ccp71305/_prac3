package com.inttra.mercury.visibility.inbound.config;

import com.inttra.mercury.visibility.common.config.VisibilityApplicationConfig;

public class VisibilityInboundApplicationConfig extends VisibilityApplicationConfig {

    private InboundProcessorConfig inboundProcessorConfig;
    private ErrorEmailProcessorConfig errorEmailProcessorConfig;
    private ESTrackingConfig esTrackingConfig;
    private EmailSenderConfig emailSenderConfig;

    public InboundProcessorConfig getInboundProcessorConfig() {
        return this.inboundProcessorConfig;
    }
    public void setInboundProcessorConfig(InboundProcessorConfig inboundProcessorConfig) {
        this.inboundProcessorConfig = inboundProcessorConfig;
    }

    public ESTrackingConfig getEsTrackingConfig() {
        return esTrackingConfig;
    }
    public void setEsTrackingConfig(ESTrackingConfig esTrackingConfig) {
        this.esTrackingConfig = esTrackingConfig;
    }

    public EmailSenderConfig getEmailSenderConfig() {return this.emailSenderConfig;}
    public void setEmailSenderConfig(EmailSenderConfig emailSenderConfig) {
        this.emailSenderConfig = emailSenderConfig;
    }

    public ErrorEmailProcessorConfig getErrorEmailProcessorConfig() {
        return this.errorEmailProcessorConfig;
    }
    public void setErrorEmailProcessorConfig(ErrorEmailProcessorConfig errorEmailProcessorConfig) {
        this.errorEmailProcessorConfig = errorEmailProcessorConfig;
    }
}

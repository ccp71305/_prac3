package com.inttra.mercury.visibility.wm.config;

import com.inttra.mercury.config.ApplicationConfiguration;
import com.inttra.mercury.dynamo.respository.module.DynamoDbConfig;
import com.inttra.mercury.visibility.common.config.EventLoggingConfig;

public class VisibilityWMEventApplicationConfig extends ApplicationConfiguration {

    private WMEventProcessorConfig wmEventProcessorConfig;
    public WMEventProcessorConfig getWmEventProcessorConfig() {
        return wmEventProcessorConfig;
    }
    public void setWmEventProcessorConfig(WMEventProcessorConfig wmEventProcessorConfig) {
        this.wmEventProcessorConfig = wmEventProcessorConfig;
    }
    private DynamoDbConfig dynamoDbConfig;
    public DynamoDbConfig getDynamoDbConfig() {
        return dynamoDbConfig;
    }
    public void setDynamoDbConfig(DynamoDbConfig dynamoDbConfig) {
        this.dynamoDbConfig = dynamoDbConfig;
    }

    private EventLoggingConfig eventLoggingConfig;
    public EventLoggingConfig getEventLoggingConfig() {
        return eventLoggingConfig;
    }
    public void setEventLoggingConfig(EventLoggingConfig eventLoggingConfig) {
        this.eventLoggingConfig = eventLoggingConfig;
    }

}

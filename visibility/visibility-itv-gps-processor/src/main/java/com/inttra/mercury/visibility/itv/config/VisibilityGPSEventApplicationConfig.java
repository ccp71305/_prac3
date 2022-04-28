package com.inttra.mercury.visibility.itv.config;

import com.inttra.mercury.config.ApplicationConfiguration;
import com.inttra.mercury.dynamo.respository.module.DynamoDbConfig;
import com.inttra.mercury.visibility.common.config.EventLoggingConfig;

public class VisibilityGPSEventApplicationConfig extends ApplicationConfiguration {

    private GPSEventProcessorConfig gpsEventProcessorConfig;
    public GPSEventProcessorConfig getGpsEventProcessorConfig() {
        return gpsEventProcessorConfig;
    }
    public void setGpsEventProcessorConfig(GPSEventProcessorConfig gpsEventProcessorConfig) {
        this.gpsEventProcessorConfig =  gpsEventProcessorConfig;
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

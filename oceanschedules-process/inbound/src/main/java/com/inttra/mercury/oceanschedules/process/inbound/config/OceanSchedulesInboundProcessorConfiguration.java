package com.inttra.mercury.oceanschedules.process.inbound.config;

import com.inttra.mercury.config.ApplicationConfiguration;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.EventHandlerConfig;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class OceanSchedulesInboundProcessorConfiguration extends ApplicationConfiguration {

    private String inQueueUrl;
    private int waitTimeSeconds;
    private int maxNumberOfMessages;

    private String s3WorkspaceBucket;
    private String s3PortPairDestinationPrefix;

    private int portPairSchedulesPerFileLimit;

    private EventHandlerConfig eventHandlerConfig;
}

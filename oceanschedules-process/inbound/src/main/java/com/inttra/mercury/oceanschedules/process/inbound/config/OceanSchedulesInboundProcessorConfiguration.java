package com.inttra.mercury.oceanschedules.process.inbound.config;

import com.inttra.mercury.config.ApplicationConfiguration;
import com.inttra.mercury.oceanschedules.process.common.config.BaseAWSConfig;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.EventHandlerConfig;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class OceanSchedulesInboundProcessorConfiguration extends ApplicationConfiguration {

    private BaseAWSConfig awsConfig;

    private String s3WorkspaceBucket;
    private String s3StagingPath;
    private String s3LogPath;

    private int portPairSchedulesPerFileLimit;

    private EventHandlerConfig eventHandlerConfig;
}

package com.inttra.mercury.oceanschedules.process.outbound;

import com.inttra.mercury.config.ApplicationConfiguration;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class OceanSchedulesOutboundProcessorConfiguration extends ApplicationConfiguration {

    private String inQueueUrl;
    private int waitTimeSeconds;
    private int maxNumberOfMessages;

    private String s3WorkspaceBucket;
}

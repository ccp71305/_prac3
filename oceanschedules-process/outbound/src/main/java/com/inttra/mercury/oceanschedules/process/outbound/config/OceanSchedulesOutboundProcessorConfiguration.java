package com.inttra.mercury.oceanschedules.process.outbound.config;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.EventHandlerConfig;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

@Setter
@Getter
public class OceanSchedulesOutboundProcessorConfiguration implements Serializable {

    @JsonProperty
    private S3Config s3Config;

    @JsonProperty
    private SparkConfig sparkConfig;

    @JsonProperty
    private List<ServiceDefinition> serviceDefinitions;

    private String inQueueUrl;
    private int waitTimeSeconds;
    private int maxNumberOfMessages;
    private Boolean exitOnEmptyQueue;
    private String outQueueUrl;
    private String snsTopicArn;
    private int emrBlockDuration;
    private Date emrStartDate;

    private EventHandlerConfig eventHandlerConfig;
}

package com.inttra.mercury.oceanschedules.process.common.config;

import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

@Setter
@Getter
public class BaseAWSConfig {
    @NotNull
    @Size(min=1)
    private String inQueueUrl;

    @Min(0)
    private int waitTimeSeconds;

    @Min(1)
    private int maxNumberOfMessages;

    @NotNull
    private Boolean exitOnEmptyQueue;

    @NotNull
    @Size(min=1)
    private String snsTopicArn;

    @NotNull
    @Size(min=1)
    private String componentName;
}

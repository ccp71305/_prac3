package com.inttra.mercury.booking.config;

import lombok.Data;
import org.hibernate.validator.constraints.NotEmpty;

import jakarta.validation.constraints.NotNull;

@Data
public class AppianWayConfig {

    @NotNull
    @NotEmpty
    private String s3WorkSpaceLocation;

    @NotNull
    @NotEmpty
    private String transformerSQSUrl;

    @NotNull
    @NotEmpty
    private String inQueueUrl;

    @NotNull
    @NotEmpty
    private String distributorQueueUrl;

    @NotNull
    @NotEmpty
    private String snsTopicARN;

    private int waitTimeSeconds;
    private int maxNumberOfMessages;
    private int parallelism;

    private boolean listenerEnabled = true;

    private boolean outboundEnabled = true;

}

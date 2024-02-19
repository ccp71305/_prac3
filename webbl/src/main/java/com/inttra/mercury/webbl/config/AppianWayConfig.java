package com.inttra.mercury.webbl.config;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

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
    private String inPDFQueueUrl;

    @NotNull
    @NotEmpty
    private String inZIPQueueUrl;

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

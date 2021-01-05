package com.inttra.mercury.visibility.config;

import lombok.Data;

@Data
public class SQSConfig {
    private int messagesPerRead;
    private int waitInSeconds;
    private String inputUrl;
    private String inputUrlDLQ;
    private String outputUrl;

}

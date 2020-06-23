package com.inttra.mercury.reportbridge.config;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.NonNull;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SQSConfiguration {

    @NonNull
    private String name;

    @NonNull
    private String queueUrl;

    private boolean isEnabled;

    private int waitTimeInSeconds;

    private int maxNumberOfMessages;

}

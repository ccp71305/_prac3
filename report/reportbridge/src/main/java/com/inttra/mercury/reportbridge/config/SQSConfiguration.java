package com.inttra.mercury.reportbridge.config;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.NonNull;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SQSConfiguration {

    @NonNull
    private String name;

    @NonNull
    private String queueUrl;

    private int waitTimeInSeconds;

    private int maxNumberOfMessages;

}

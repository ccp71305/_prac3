package com.inttra.mercury.reportbridge.config;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class FeedConfiguration {

    private SQSConfiguration sqsConfiguration;

    private int minimumThreadCount;

    private int maximumThreadCount;

    private boolean enabled;
}


package com.inttra.mercury.reportbridge.config;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class FeedConfiguration {

    private SQSConfiguration sqsConfiguration;

    private int minimumThreadCount;

    private int maximumThreadCount;

    private boolean enabled;

    private String s3BucketName;

    private boolean feedInclusionFilterEnabled = false;

    private List<FeedInclusionFilter> feedInclusionFilterList;
}


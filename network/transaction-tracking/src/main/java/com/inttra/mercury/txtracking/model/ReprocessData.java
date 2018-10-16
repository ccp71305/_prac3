package com.inttra.mercury.txtracking.model;

import lombok.Data;
import lombok.Builder;

@Data
@Builder
public class ReprocessData {
    private String content;
    private String queueName;
    private String workflowId;
    private String trackingId;
}

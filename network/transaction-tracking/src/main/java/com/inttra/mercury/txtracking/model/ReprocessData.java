package com.inttra.mercury.txtracking.model;

import lombok.Data;
import lombok.Getter;

@Data
@Getter
public class ReprocessData {
    private String content;
    private String queueName;
    private String workflowId;
    private String trackingId;
}

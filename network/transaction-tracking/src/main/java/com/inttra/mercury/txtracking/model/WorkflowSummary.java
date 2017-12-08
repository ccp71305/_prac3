package com.inttra.mercury.txtracking.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class WorkflowSummary {
    private String workflowId;
    private String parentWorkflowId;
    private String rootWorkflowId;
    private String direction;
    private String startTimestamp;
    private String format;
    private String context;
    private String deliveryFileName;
    private String inboundFileName;

}

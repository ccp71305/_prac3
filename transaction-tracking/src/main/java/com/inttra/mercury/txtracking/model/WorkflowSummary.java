package com.inttra.mercury.txtracking.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class WorkflowSummary {
    private String workflowId;
    private String parentWorkflowId;
    private String direction;
    private String startTimestamp;
    private String format;
    private String context;

}

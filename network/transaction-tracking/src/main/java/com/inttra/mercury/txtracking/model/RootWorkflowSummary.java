package com.inttra.mercury.txtracking.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class RootWorkflowSummary {
    private String rootWorkflowId;
    private String integrationProfileName;
    private String startTimestamp;
}

package com.inttra.mercury.oceanschedules.process.common.listener.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.model.WorkflowAware;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
public final class MetaData implements WorkflowAware {
    private String messageId;
    private String workflowId;
    private String rootWorkflowId;
    private String parentWorkflowId;
    private String bucket;
    private String fileName;
    private Projection projections;
}
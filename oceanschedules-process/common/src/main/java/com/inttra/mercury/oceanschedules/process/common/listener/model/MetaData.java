package com.inttra.mercury.oceanschedules.process.common.listener.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.model.WorkflowAware;
import lombok.AllArgsConstructor;
import lombok.Getter;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
@JsonIgnoreProperties(ignoreUnknown = true)
@AllArgsConstructor
@Getter
public final class MetaData implements WorkflowAware {

    private final String messageId;
    private final String workflowId;
    private final String rootWorkflowId;
    private final String parentWorkflowId;
    private final String bucket;
    private final String fileName;
    private final Projection projections;

    public MetaData() {
        this.messageId = null;
        this.workflowId = null;
        this.rootWorkflowId = null;
        this.parentWorkflowId = null;
        this.bucket = null;
        this.fileName = null;
        this.projections = null;
    }

}

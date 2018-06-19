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

    private final String messageId;
    private final String workflowId;
    private final String rootWorkflowId;
    private final String parentWorkflowId;
    private final String bucket;
    private final String fileName;
    private final Projection projections;
}

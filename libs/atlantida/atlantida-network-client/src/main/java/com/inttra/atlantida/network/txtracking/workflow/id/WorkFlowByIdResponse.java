package com.inttra.atlantida.network.txtracking.workflow.id;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.atlantida.network.txtracking.SimpleTxTrackingWorkflow;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
class WorkFlowByIdResponse {
    private SimpleTxTrackingWorkflow workflow;
}

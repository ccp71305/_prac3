package com.inttra.atlantida.network.txtracking;

import lombok.Data;

@Data
public class SimpleTxTrackingWorkflow implements TxTrackingWorkflow {
    private String rootWorkflowId;
    private String workflowId;
}

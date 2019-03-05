package com.inttra.atlantida.network.txtracking.workflow.keyvalue;

import com.inttra.atlantida.network.txtracking.SimpleTxTrackingWorkflow;
import com.inttra.atlantida.network.txtracking.TxTrackingWorkflowList;
import lombok.Data;

import java.util.List;

@Data
class WorkFlowsByKeyValueResponse implements TxTrackingWorkflowList {
    private int total;
    private List<SimpleTxTrackingWorkflow> workflows;
}

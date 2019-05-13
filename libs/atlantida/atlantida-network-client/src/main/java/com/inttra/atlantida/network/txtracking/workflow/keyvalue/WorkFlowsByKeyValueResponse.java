package com.inttra.atlantida.network.txtracking.workflow.keyvalue;

import com.inttra.atlantida.network.txtracking.SimpleTxTrackingWorkflow;
import com.inttra.atlantida.network.txtracking.TxTrackingWorkflowList;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
class WorkFlowsByKeyValueResponse implements TxTrackingWorkflowList {
    private int total;
    private List<SimpleTxTrackingWorkflow> workflows;
}

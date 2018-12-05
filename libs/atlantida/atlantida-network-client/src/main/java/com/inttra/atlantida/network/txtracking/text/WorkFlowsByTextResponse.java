package com.inttra.atlantida.network.txtracking.text;

import com.inttra.atlantida.network.txtracking.SimpleTxTrackingWorkflow;
import lombok.Data;

import java.util.List;

@Data
class WorkFlowsByTextResponse {
    private List<SimpleTxTrackingWorkflow> workflows;
}

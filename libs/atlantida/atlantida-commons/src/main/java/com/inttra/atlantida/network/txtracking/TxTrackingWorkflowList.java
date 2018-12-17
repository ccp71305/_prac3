package com.inttra.atlantida.network.txtracking;

import java.util.List;

public interface TxTrackingWorkflowList {
    int getTotal();

    List<? extends TxTrackingWorkflow> getWorkflows();
}

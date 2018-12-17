package com.inttra.atlantida.network.txtracking;

import com.inttra.atlantida.appianway.WorkflowAware;

public interface TxTrackingWorkflow extends WorkflowAware {
    String getErrorMessage();
    Integer getBatchSize();
    String getStatus();
}

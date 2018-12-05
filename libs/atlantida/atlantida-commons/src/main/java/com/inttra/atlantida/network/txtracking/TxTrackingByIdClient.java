package com.inttra.atlantida.network.txtracking;

public interface TxTrackingByIdClient {
    TxTrackingWorkflow workflowById(String workflowId) throws TxTrackingWorkflowNotFoundException;
}

package com.inttra.atlantida.network.txtracking;

public interface TxTrackingReprocessEventClient {
    TxTrackingReprocessEvent reprocessEvent(String workflowId, String runId);
}

package com.inttra.atlantida.network.txtracking;

public interface TxTrackingReprocessEventClient {
    TxTrackingReprocessEvent reprocessEvents(String workflowId, String runId);
}

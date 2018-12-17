package com.inttra.atlantida.network.txtracking;

import java.util.Map;

public interface TxTrackingByKeyValueClient {
    TxTrackingWorkflowList workflowsByKeyValue(Map<String, String> queryParams);
}

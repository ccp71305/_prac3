package com.inttra.atlantida.network.txtracking;

import java.util.List;

public interface TxTrackingByTextClient {
    List<? extends TxTrackingWorkflow> workflowsByText(String text);
}

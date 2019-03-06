package com.inttra.atlantida.network.txtracking;

import com.inttra.atlantida.appianway.WorkflowAware;

import java.time.LocalDateTime;
import java.util.List;

public interface TxTrackingWorkflow extends WorkflowAware {
    String getErrorMessage();
    Integer getBatchSize();
    String getStatus();
    LocalDateTime getStartTimestamp();
    LocalDateTime getEndTimestamp();
    List<? extends TxTrackingComponent> getComponents();
}

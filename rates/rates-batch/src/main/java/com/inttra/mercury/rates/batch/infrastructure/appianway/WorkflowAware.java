package com.inttra.mercury.rates.batch.infrastructure.appianway;

public interface WorkflowAware {

    String getWorkflowId();

    String getParentWorkflowId();

    String getRootWorkflowId();
}

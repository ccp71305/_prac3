package com.inttra.mercury.txtracking.model;

public interface WorkflowAware {

    String getWorkflowId();

    String getParentWorkflowId();

    String getRootWorkflowId();
}

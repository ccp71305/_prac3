package com.inttra.mercury.common.task;

public interface WorkflowAware {

    String getWorkflowId();

    String getParentWorkflowId();

    String getRootWorkflowId();
}

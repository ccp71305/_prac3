package com.inttra.mercury.common.appianway;

public interface WorkflowAware {

    String getWorkflowId();

    String getParentWorkflowId();

    String getRootWorkflowId();
}

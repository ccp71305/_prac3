package com.inttra.atlantida.appianway;

public interface WorkflowAware {

    String getWorkflowId();

    String getParentWorkflowId();

    String getRootWorkflowId();
}

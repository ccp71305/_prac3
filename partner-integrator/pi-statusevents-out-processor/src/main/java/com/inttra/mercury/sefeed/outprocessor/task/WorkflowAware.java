package com.inttra.mercury.sefeed.outprocessor.task;

public interface WorkflowAware {

    String getWorkflowId();

    String getParentWorkflowId();

    String getRootWorkflowId();
}

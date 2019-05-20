package com.inttra.mercury.sefeed.outprocessor.support;

public interface WorkflowAware {

    String getWorkflowId();

    String getParentWorkflowId();

    String getRootWorkflowId();
}

package com.inttra.mercury.oceanschedules.process.common.eventhandler.model;

public interface WorkflowAware {

    String getWorkflowId();

    String getParentWorkflowId();

    String getRootWorkflowId();
}


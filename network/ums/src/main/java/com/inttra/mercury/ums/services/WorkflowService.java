package com.inttra.mercury.ums.services;

import com.google.inject.Inject;
import com.inttra.mercury.ums.model.workflows.Workflows;
import com.inttra.mercury.util.ResourceHelper;
import lombok.extern.slf4j.Slf4j;

/**
 *  Service for WorkFlow.
 */
@Slf4j
public class WorkflowService {

    private static final String WORKFLOW_PATH = "workflow/workflows.json";

    @Inject
    public WorkflowService() {

    }

    /**
     * Get Workflows.
     * @return
     */
    public Workflows getWorkflows() {
        try {
            return ResourceHelper.getJsonResource(WORKFLOW_PATH, Workflows.class);
        } catch (Exception e) {
            throw new RuntimeException("Error while fetching workflows.", e);
        }
    }
}

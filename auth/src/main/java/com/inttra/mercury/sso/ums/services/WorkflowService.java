package com.inttra.mercury.sso.ums.services;

import com.google.inject.Inject;
import com.inttra.mercury.sso.ums.model.Workflows;
import com.inttra.mercury.utils.misc.ResourceHelper;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class WorkflowService {

    private static final String WORKFLOW_PATH = "sso/ums/workflows.json";

    @Inject
    public WorkflowService() {

    }

    public Workflows getWorkflows() {
        try {
            return ResourceHelper.getResourceAsObject(WORKFLOW_PATH, Workflows.class);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

}

package com.inttra.mercury.sso.ums.services;

import com.inttra.mercury.sso.ums.model.Workflows;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

public class WorkflowServiceTest {

    private static final String WORKFLOW_PATH = "/sso/ums/workflows.json";

    private WorkflowService workflowService;

    @Before
    public void setUp() throws Exception {
        workflowService = new WorkflowService();
    }

    @Test
    public void getWorkflows() throws IOException {
        Workflows workflows = workflowService.getWorkflows();
        assertNotNull(workflows);
        assertNotNull(workflows.getWorkflows());
        assertEquals(2, workflows.getWorkflows().size());
        assertEquals(3, workflows.getWorkflows().get(0).getAttributes().size());
    }
}

package com.inttra.mercury.ums.services;

import com.inttra.mercury.ums.model.workflows.Workflows;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

public class WorkflowServiceTest {

    private WorkflowService workflowService;

    @Before
    public void setUp() {
        workflowService = new WorkflowService();
    }

    @Test
    public void getWorkflows() {
        Workflows workflows = workflowService.getWorkflows();
        assertNotNull(workflows);
        assertNotNull(workflows.getWorkflows());
        assertEquals(2, workflows.getWorkflows().size());
        assertEquals(3, workflows.getWorkflows().get(0).getAttributes().size());
    }
}

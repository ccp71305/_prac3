package com.inttra.mercury.ums.services;

import com.inttra.mercury.ums.model.workflows.Workflows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("WorkflowService - Unit Tests")
class WorkflowServiceUnitTest {

    private WorkflowService workflowService;

    @BeforeEach
    void setUp() {
        workflowService = new WorkflowService();
    }

    // ==================== Constructor Tests ====================

    @Test
    @DisplayName("constructor - should create instance successfully")
    void constructor_shouldCreateInstanceSuccessfully() {
        WorkflowService service = new WorkflowService();
        
        assertNotNull(service);
    }

    // ==================== getWorkflows Tests ====================

    @Test
    @DisplayName("getWorkflows - should return workflows from JSON resource")
    void getWorkflows_shouldReturnWorkflowsFromJsonResource() {
        Workflows workflows = workflowService.getWorkflows();
        
        assertNotNull(workflows);
        assertNotNull(workflows.getWorkflows());
    }

    @Test
    @DisplayName("getWorkflows - should return workflows with expected size")
    void getWorkflows_shouldReturnWorkflowsWithExpectedSize() {
        Workflows workflows = workflowService.getWorkflows();
        
        assertNotNull(workflows);
        assertNotNull(workflows.getWorkflows());
        assertEquals(2, workflows.getWorkflows().size());
    }

    @Test
    @DisplayName("getWorkflows - should return workflows with attributes")
    void getWorkflows_shouldReturnWorkflowsWithAttributes() {
        Workflows workflows = workflowService.getWorkflows();
        
        assertNotNull(workflows);
        assertNotNull(workflows.getWorkflows());
        assertTrue(workflows.getWorkflows().size() > 0);
        assertNotNull(workflows.getWorkflows().get(0).getAttributes());
        assertEquals(3, workflows.getWorkflows().get(0).getAttributes().size());
    }

    @Test
    @DisplayName("getWorkflows - should return workflows with workflow IDs")
    void getWorkflows_shouldReturnWorkflowsWithWorkflowIds() {
        Workflows workflows = workflowService.getWorkflows();
        
        assertNotNull(workflows);
        assertNotNull(workflows.getWorkflows());
        assertTrue(workflows.getWorkflows().size() > 0);
        assertNotNull(workflows.getWorkflows().get(0).getId());
    }

    @Test
    @DisplayName("getWorkflows - should return workflows with display names")
    void getWorkflows_shouldReturnWorkflowsWithDisplayNames() {
        Workflows workflows = workflowService.getWorkflows();
        
        assertNotNull(workflows);
        assertNotNull(workflows.getWorkflows());
        assertTrue(workflows.getWorkflows().size() > 0);
        assertNotNull(workflows.getWorkflows().get(0).getDisplayName());
    }

    @Test
    @DisplayName("getWorkflows - should return workflows with admin flag")
    void getWorkflows_shouldReturnWorkflowsWithAdminFlag() {
        Workflows workflows = workflowService.getWorkflows();
        
        assertNotNull(workflows);
        assertNotNull(workflows.getWorkflows());
        assertTrue(workflows.getWorkflows().size() > 0);
        
        // Check that at least one workflow has admin flag set to true
        boolean hasAdminWorkflow = workflows.getWorkflows().stream()
                .anyMatch(w -> w.isAdmin());
        assertTrue(hasAdminWorkflow);
    }

    @Test
    @DisplayName("getWorkflows - should return consistent results on multiple calls")
    void getWorkflows_shouldReturnConsistentResultsOnMultipleCalls() {
        Workflows workflows1 = workflowService.getWorkflows();
        Workflows workflows2 = workflowService.getWorkflows();
        
        assertNotNull(workflows1);
        assertNotNull(workflows2);
        assertEquals(workflows1.getWorkflows().size(), workflows2.getWorkflows().size());
    }

    @Test
    @DisplayName("getWorkflows - should return workflows with all expected attributes")
    void getWorkflows_shouldReturnWorkflowsWithAllExpectedAttributes() {
        Workflows workflows = workflowService.getWorkflows();
        
        assertNotNull(workflows);
        assertNotNull(workflows.getWorkflows());
        assertTrue(workflows.getWorkflows().size() >= 2);
        
        // Verify first workflow has expected attributes
        assertNotNull(workflows.getWorkflows().get(0));
        assertNotNull(workflows.getWorkflows().get(0).getId());
        assertNotNull(workflows.getWorkflows().get(0).getDisplayName());
        assertNotNull(workflows.getWorkflows().get(0).getAttributes());
        
        // Verify second workflow has expected attributes
        assertNotNull(workflows.getWorkflows().get(1));
        assertNotNull(workflows.getWorkflows().get(1).getId());
        assertNotNull(workflows.getWorkflows().get(1).getDisplayName());
        assertNotNull(workflows.getWorkflows().get(1).getAttributes());
    }

    @Test
    @DisplayName("getWorkflows - workflows should have non-empty IDs")
    void getWorkflows_workflowsShouldHaveNonEmptyIds() {
        Workflows workflows = workflowService.getWorkflows();
        
        assertNotNull(workflows);
        workflows.getWorkflows().forEach(workflow -> {
            assertNotNull(workflow.getId());
            assertTrue(workflow.getId().length() > 0);
        });
    }

    @Test
    @DisplayName("getWorkflows - workflows should have non-empty display names")
    void getWorkflows_workflowsShouldHaveNonEmptyDisplayNames() {
        Workflows workflows = workflowService.getWorkflows();
        
        assertNotNull(workflows);
        workflows.getWorkflows().forEach(workflow -> {
            assertNotNull(workflow.getDisplayName());
            assertTrue(workflow.getDisplayName().length() > 0);
        });
    }

    @Test
    @DisplayName("getWorkflows - each workflow should have attributes")
    void getWorkflows_eachWorkflowShouldHaveAttributes() {
        Workflows workflows = workflowService.getWorkflows();
        
        assertNotNull(workflows);
        workflows.getWorkflows().forEach(workflow -> {
            assertNotNull(workflow.getAttributes());
            assertTrue(workflow.getAttributes().size() > 0);
        });
    }

    @Test
    @DisplayName("getWorkflows - workflow attributes should have IDs")
    void getWorkflows_workflowAttributesShouldHaveIds() {
        Workflows workflows = workflowService.getWorkflows();
        
        assertNotNull(workflows);
        workflows.getWorkflows().forEach(workflow -> {
            workflow.getAttributes().forEach(attribute -> {
                assertNotNull(attribute.getId());
            });
        });
    }

    @Test
    @DisplayName("getWorkflows - workflow attributes should have display names")
    void getWorkflows_workflowAttributesShouldHaveDisplayNames() {
        Workflows workflows = workflowService.getWorkflows();
        
        assertNotNull(workflows);
        workflows.getWorkflows().forEach(workflow -> {
            workflow.getAttributes().forEach(attribute -> {
                assertNotNull(attribute.getDisplayName());
            });
        });
    }

    @Test
    @DisplayName("getWorkflows - workflow attributes should have attribute IDs and names")
    void getWorkflows_workflowAttributesShouldHaveAttributeIdsAndNames() {
        Workflows workflows = workflowService.getWorkflows();
        
        assertNotNull(workflows);
        workflows.getWorkflows().forEach(workflow -> {
            workflow.getAttributes().forEach(attribute -> {
                assertNotNull(attribute.getId());
                assertNotNull(attribute.getDisplayName());
            });
        });
    }

    @Test
    @DisplayName("getWorkflows - should contain expected workflow IDs")
    void getWorkflows_shouldContainExpectedWorkflowIds() {
        Workflows workflows = workflowService.getWorkflows();
        
        assertNotNull(workflows);
        assertNotNull(workflows.getWorkflows());
        
        // Check for expected workflow IDs
        boolean hasUserWorkflow = workflows.getWorkflows().stream()
                .anyMatch(w -> w.getId().contains("user-workflow"));
        boolean hasAdminWorkflow = workflows.getWorkflows().stream()
                .anyMatch(w -> w.getId().contains("admin-workflow"));
        
        assertTrue(hasUserWorkflow || hasAdminWorkflow, 
                "Should contain at least one user or admin workflow");
    }

    @Test
    @DisplayName("getWorkflows - should handle repeated calls without errors")
    void getWorkflows_shouldHandleRepeatedCallsWithoutErrors() {
        for (int i = 0; i < 5; i++) {
            Workflows workflows = workflowService.getWorkflows();
            assertNotNull(workflows);
            assertNotNull(workflows.getWorkflows());
            assertEquals(2, workflows.getWorkflows().size());
        }
    }
}

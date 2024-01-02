package com.inttra.mercury.ums.misc;

import com.inttra.mercury.ums.model.workflows.Workflow;
import com.inttra.mercury.ums.model.workflows.Workflows;

import jakarta.servlet.http.HttpServletRequest;

/**
 *  Utils class
 */
public class Utils {
    private static final String CURRENT_USER_STR = "current-user";
    private static final String AUTHORIZATION = "Authorization";

    /**
     * Get token from header HttpServletRequest
     * @param httpServletRequest
     * @return token as String
     */
    public static String getToken(HttpServletRequest httpServletRequest) {
        return httpServletRequest.getHeader(AUTHORIZATION);
    }

    /**
     *  get Current user from header
     * @param httpServletRequest
     * @return CurrentUser(emailaddress) as String
     */
    public static String getCurrentUser(HttpServletRequest httpServletRequest) {
        return httpServletRequest.getHeader(CURRENT_USER_STR);
    }

    /**
     * Get admin workflow.
     * @param workflows
     * @return workflow
     */
    public static String getAdminWorkFlowId(Workflows workflows) {
        return workflows.getWorkflows().stream()
                .filter(Workflow::isAdmin)
                .map(Workflow::getId)
                .findFirst().orElse(null);
    }

    /**
     * get user workflow.
     * @param workflows
     * @return workflow
     */
    public static String getUserWorkFlowId(Workflows workflows) {
        return workflows.getWorkflows().stream()
                .filter(wf ->!wf.isAdmin())
                .map(Workflow::getId)
                .findFirst().orElse(null);
    }

    /**
     * Get workflow for id.
     * @param workflows
     * @param workflowId
     * @return workflow
     */
    public static Workflow getWorkFlow(Workflows workflows, String workflowId) {
        return workflows.getWorkflows().stream()
                .filter(wf -> workflowId.equalsIgnoreCase(wf.getId()))
                .findFirst().orElse(null);
    }

    public static boolean tryIntParse(String valueToParse) {
        try {
            Integer.parseInt(valueToParse);
            return true;
        } catch (NumberFormatException ex) {
            return false;
        }
    }
}

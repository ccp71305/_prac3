package com.inttra.mercury.ums.misc;

import com.inttra.mercury.ums.model.workflows.Workflow;
import com.inttra.mercury.ums.model.workflows.Workflows;

import javax.servlet.http.HttpServletRequest;

public class Utils {
    private static final String CURRENT_USER_STR = "current-user";
    private static final String AUTHORIZATION = "Authorization";

    public static String getToken(HttpServletRequest httpServletRequest) {
        return httpServletRequest.getHeader(AUTHORIZATION);
    }

    public static String getCurrentUser(HttpServletRequest httpServletRequest) {
        return httpServletRequest.getHeader(CURRENT_USER_STR);
    }

    public static String getAdminWorkFlowId(Workflows workflows) {
        return workflows.getWorkflows().stream().filter(Workflow::isAdmin).map(Workflow::getId).findFirst().orElse(null);
    }

    public static String getUserWorkFlowId(Workflows workflows) {
        return workflows.getWorkflows().stream().filter(wf ->!wf.isAdmin()).map(Workflow::getId).findFirst().orElse(null);
    }

    public static Workflow getWorkFlow(Workflows workflows, String workflowId) {
        return workflows.getWorkflows().stream().filter(wf -> workflowId.equalsIgnoreCase(wf.getId())).findFirst().orElse(null);
    }
}

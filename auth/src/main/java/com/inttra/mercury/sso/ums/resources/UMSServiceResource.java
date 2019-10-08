package com.inttra.mercury.sso.ums.resources;

import com.inttra.mercury.sso.ums.model.Workflows;
import com.inttra.mercury.sso.ums.services.WorkflowService;

import javax.inject.Inject;
import javax.inject.Singleton;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.MediaType;
import java.io.IOException;

@Singleton
@Path("/ums")
@Produces(MediaType.APPLICATION_JSON)
public class UMSServiceResource {
    private WorkflowService workflowService;

    @Inject
    public UMSServiceResource(WorkflowService workflowService) {
        this.workflowService = workflowService;
    }

    @GET
    @Path("/workflows")
    public Workflows getWorkflows() {
        try {
            return workflowService.getWorkflows();
        } catch (IOException e) {
            throw new WebApplicationException(e);
        }
    }
}

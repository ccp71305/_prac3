package com.inttra.mercury.ums.resources;

import com.inttra.mercury.ums.model.Options;
import com.inttra.mercury.ums.model.Workflows;
import com.inttra.mercury.ums.services.OptionsService;
import com.inttra.mercury.ums.services.WorkflowService;

import javax.annotation.security.RolesAllowed;
import javax.inject.Inject;
import javax.inject.Singleton;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.MediaType;

@Singleton
@Path("/ums")
@Produces(MediaType.APPLICATION_JSON)
public class UMSServiceResource {
    private WorkflowService workflowService;
    private OptionsService optionsService;

    @Inject
    public UMSServiceResource(WorkflowService workflowService, OptionsService optionsService) {
        this.workflowService = workflowService;
        this.optionsService = optionsService;
    }

    @GET
    @Path("/workflows")
    public Workflows getWorkflows() {
        try {
            return workflowService.getWorkflows();
        } catch (Exception e) {
            throw new WebApplicationException(e);
        }
    }

    @GET
    @Path("/workflows/{workflowId}/attributes/{attributeId}/options")
    @RolesAllowed({"NETWORK_ADMIN"})
    public Options getOptions(@PathParam("workflowId") String workflowId, @PathParam("attributeId") String attributeId ,
                              @QueryParam("appRefId") String appRefId,
                              @QueryParam("limit") Integer limit,
                              @QueryParam("offset") Integer offset,
                              @QueryParam("searchText") String searchText,
                              @QueryParam("locale") String locale,
                              @QueryParam("previousSelections") String previousSelections,
                              @QueryParam("adminSelections") String adminSelections,
                              @QueryParam("isAdmin") Boolean isAdmin) {

        return optionsService.getOptions(workflowId,
                attributeId,
                adminSelections,
                appRefId,
                limit,
                offset,
                searchText,
                locale,
                previousSelections,
                isAdmin);

    }
}

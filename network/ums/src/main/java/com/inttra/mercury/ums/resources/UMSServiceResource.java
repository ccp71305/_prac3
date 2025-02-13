package com.inttra.mercury.ums.resources;

import com.codahale.metrics.annotation.Timed;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.ums.misc.Utils;
import com.inttra.mercury.ums.model.ErrorResponse;
import com.inttra.mercury.ums.model.Options.Options;
import com.inttra.mercury.ums.model.user.DeprovisioningRequest;
import com.inttra.mercury.ums.model.user.DeprovisioningResponse;
import com.inttra.mercury.ums.model.user.ProvisioningRequest;
import com.inttra.mercury.ums.model.user.UserProvisioningRequest;
import com.inttra.mercury.ums.model.user.UserSelections;
import com.inttra.mercury.ums.model.user.ProvisioningModificationRequest;
import com.inttra.mercury.ums.model.user.Users;
import com.inttra.mercury.ums.model.validation.ValidationRequest;
import com.inttra.mercury.ums.model.validation.ValidationResponse;
import com.inttra.mercury.ums.model.workflows.Workflows;
import com.inttra.mercury.ums.services.OptionsService;
import com.inttra.mercury.ums.services.UserMgmtService;
import com.inttra.mercury.ums.services.WorkflowService;
import lombok.extern.slf4j.Slf4j;

import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.PATCH;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import java.util.Arrays;
import java.util.Collections;

@Path("/ums")
@Produces(MediaType.APPLICATION_JSON)
@Slf4j
public class UMSServiceResource {
    private WorkflowService workflowService;
    private OptionsService optionsService;
    private UserMgmtService userMgmtService;

    @Inject
    public UMSServiceResource(WorkflowService workflowService, OptionsService optionsService, UserMgmtService userMgmtService) {
        this.workflowService = workflowService;
        this.optionsService = optionsService;
        this.userMgmtService = userMgmtService;
    }

    @GET
    @Path("/workflows")
    public Workflows getWorkflows() {
        try {
            return workflowService.getWorkflows();
        } catch (Exception e) {
            log.error("Error during get workflows", e);
            throw new WebApplicationException(e);
        }
    }

    @GET
    @Path("/workflows/{workflowId}/attributes/{attributeId}/options")
    @RolesAllowed({"NETWORK_ADMIN"})
    public Response getOptions(@Context HttpServletRequest request,
                              @PathParam("workflowId") String workflowId,
                              @PathParam("attributeId") String attributeId ,
                              @QueryParam("appRefId") String appRefId,
                              @QueryParam("limit") Integer limit,
                              @QueryParam("offset") Integer offset,
                              @QueryParam("searchText") String searchText,
                              @QueryParam("locale") String locale,
                              @QueryParam("previousSelections") String previousSelections,
                              @QueryParam("adminSelections") String adminSelections) {

        try {
            Options options = optionsService.getOptions(Utils.getToken(request),
                    workflowId,
                    attributeId,
                    adminSelections,
                    limit,
                    offset,
                    searchText,
                    locale,
                    previousSelections);

            return Response.ok(options).build();
        } catch (IllegalArgumentException ex) {
            log.error("Error while fetching options: ", ex);
            throw new WebApplicationException(ex.getMessage(), Response.status(Response.Status.BAD_REQUEST).build());
        } catch (Exception ex) {
            log.error("Error while fetching options: ", ex);
            throw new WebApplicationException(ex.getMessage(), Response.status(Response.Status.INTERNAL_SERVER_ERROR).build());
        }


    }

    @POST
    @Path("/validateSelection")
    public ValidationResponse validateSelection(@Context HttpServletRequest request,
                                                @QueryParam("adminSelections") String adminSelections,
                                                @QueryParam("appRefId") String appRefId,
                                                @QueryParam("useOptionName") Boolean useOptionName,
                                                ValidationRequest validationRequest) {
        try {
            boolean useOptName = useOptionName == null ? false : useOptionName;
            return optionsService.validateSelections(Utils.getToken(request), Utils.getCurrentUser(request),
                    adminSelections, useOptName, validationRequest);
        } catch (Exception ex) {
            log.error("Error during validation.", ex);
            throw new WebApplicationException(ex.getMessage(), Response.status(Response.Status.BAD_REQUEST).build());
        }

    }

    @GET
    @Path("/users/")
    public Users getManagedUsers(@Context HttpServletRequest request,
                                 @QueryParam("adminSelections") String adminSelections,
                                 @QueryParam("appRefId") String appRefId) {
        try {
            return userMgmtService.getAllManagedUsers(Utils.getToken(request), Utils.getCurrentUser(request), adminSelections);
        } catch (Exception ex) {
            log.error("Error during validation.", ex);
            Response errorResponse = Response.status(Response.Status.BAD_REQUEST)
                    .entity(ErrorResponse.builder().errors(Collections.singletonList(ex.getMessage())).build())
                    .build();
            throw new WebApplicationException(errorResponse);
        }
    }

    @GET
    @Path("/users/{userId}")
    public UserSelections getUserSelections(@Context HttpServletRequest request,
                                            @QueryParam("adminSelections") String adminSelections,
                                            @QueryParam("appRefId") String appRefId,
                                            @PathParam("userId") String userId) {
        Response errorResponse = null;
        try {
             return userMgmtService.getUserSelections(Utils.getToken(request), Utils.getCurrentUser(request), adminSelections, appRefId, userId);
        } catch (NotFoundException ex) {
            log.error("User not found error.", ex);
            errorResponse = Response.status(Response.Status.NOT_FOUND)
                    .entity(ErrorResponse.builder().errors(Collections.singletonList("userNotFound")).build())
                    .build();
            throw new WebApplicationException(errorResponse);
        } catch (Exception ex) {
            log.error("Bad request error while getting user selections.", ex);
            errorResponse = Response.status(Response.Status.BAD_REQUEST)
                    .entity(ErrorResponse.builder().errors(Collections.singletonList(ex.getMessage())).build())
                    .build();
            throw new WebApplicationException(errorResponse);
        }
    }

    @POST
    @Path("/users/{userId}")
    @RolesAllowed({"NETWORK_ADMIN", "COMPANY_USER_ADMIN"})
    public Response createUserOrUpdateUserProfile(@Context HttpServletRequest request,
                                              @Context SecurityContext securityContext,
                                              @QueryParam("useOptionName") Boolean useOptionName,
                                              @QueryParam("adminSelections") String adminSelections,
                                              @QueryParam("appRefId") String appRefId,
                                              @PathParam("userId") String userId,
                                              UserProvisioningRequest userProvisioningRequest) {
        try {
            boolean useOptName = useOptionName == null ? false : useOptionName;
            InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
            if(userProvisioningRequest.getSelections() != null) {
                userMgmtService.addUser(loggedInUser,
                        Utils.getToken(request), Utils.getCurrentUser(request),
                        adminSelections, useOptName, userId, userProvisioningRequest);
            }
            else {
                userMgmtService.updateUserProfile(Utils.getToken(request), Utils.getCurrentUser(request),
                        adminSelections, useOptName, userId, userProvisioningRequest);
            }
            return Response.ok().build();
        } catch (Exception ex) {
            log.error("Error during user upsert.", ex);
            Response errorResponse = Response.status(Response.Status.BAD_REQUEST)
                    .entity(ErrorResponse.builder().errors(Arrays.asList(ex.getMessage(), userProvisioningRequest)).build())
                    .build();
            throw new WebApplicationException(errorResponse);
        }
    }

    @PUT
    @Path("/users/{userId}/selections")
    @Timed
    @RolesAllowed({"NETWORK_ADMIN", "COMPANY_USER_ADMIN"})
    public Response addSelectionsToUser(@Context HttpServletRequest request,
                                    @QueryParam("useOptionName") Boolean useOptionName,
                                    @QueryParam("adminSelections") String adminSelections,
                                    @PathParam("userId") String userId,
                                    ProvisioningRequest provisioningRequest) {
        try {
            boolean useOptName = useOptionName == null ? false : useOptionName;
            userMgmtService.addNewSelections(Utils.getToken(request), Utils.getCurrentUser(request),
                    adminSelections, userId, useOptName, provisioningRequest);
            return Response.ok().build();
        } catch (Exception ex) {
            log.error("Error while adding selections to user.", ex);
            Response errorResponse = Response.status(Response.Status.BAD_REQUEST)
                    .entity(ErrorResponse.builder().errors(Arrays.asList(ex.getMessage(), provisioningRequest)).build())
                    .build();
            throw new WebApplicationException(errorResponse);
        }
    }

    @PATCH
    @Path("/users/{userId}/selections")
    @Timed
    @RolesAllowed({"NETWORK_ADMIN", "COMPANY_USER_ADMIN", "USER_MGMT_ADMIN"})
    public Response modifySelection(@Context HttpServletRequest request,
                                    @Context SecurityContext securityContext,
                                    @QueryParam("adminSelections") String adminSelections,
                                    @QueryParam("useOptionName") Boolean useOptionName ,
                                    @PathParam("userId") String userId ,
                                    ProvisioningModificationRequest provisioningModificationRequest ){
        //modify or replace one or more existing provisioning selections .
        try {
            boolean useOptName = useOptionName == null ? false : useOptionName;
            InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
            userMgmtService.modifySelection(Utils.getToken(request), Utils.getCurrentUser(request),
                    adminSelections, useOptName, userId, loggedInUser, provisioningModificationRequest);
            return Response.ok().build();
        } catch (Exception ex) {
            log.error("Error while Modifying user.", ex);
            Response errorResponse = Response.status(Response.Status.BAD_REQUEST)
                    .entity(ErrorResponse.builder().errors(Arrays.asList(ex.getMessage(), provisioningModificationRequest)).build())
                    .build();
            throw new WebApplicationException(errorResponse);
        }
    }

    @DELETE
    @Path("/users/{userId}/selections")
    @Timed
    @RolesAllowed({"NETWORK_ADMIN", "COMPANY_USER_ADMIN"})
    public Response deleteSelections(@Context HttpServletRequest request,
                                                   @QueryParam("useOptionName") Boolean useOptionName,
                                                   @QueryParam("adminSelections") String adminSelections,
                                                   @PathParam("userId") String userId,
                                                   DeprovisioningRequest deprovisioningRequest) {
        try {
            boolean useOptName = useOptionName == null ? false : useOptionName;
            userMgmtService.deleteSelections(Utils.getToken(request), Utils.getCurrentUser(request), adminSelections, userId, useOptName, deprovisioningRequest);
            return Response.ok(DeprovisioningResponse.builder().userDeprovisioned(true).build()).build();
        } catch (Exception ex) {
            log.error("Error while deleting selections to user.", ex);
            Response errorResponse = Response.status(Response.Status.BAD_REQUEST)
                    .entity(ErrorResponse.builder().errors(Arrays.asList(ex.getMessage(), deprovisioningRequest)).build())
                    .build();
            throw new WebApplicationException(errorResponse);
        }
    }


}

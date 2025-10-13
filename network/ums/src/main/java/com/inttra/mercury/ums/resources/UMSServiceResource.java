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
import com.inttra.mercury.ums.model.validation.SelectionError;
import com.inttra.mercury.ums.model.validation.SelectionErrorResponse;
import com.inttra.mercury.ums.model.validation.AddSelectionsErrorResponse;
import com.inttra.mercury.ums.model.validation.ErrorSelection;
import com.inttra.mercury.ums.model.validation.ErrorSelectionAttribute;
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
import java.util.Enumeration;
import java.util.List;
import java.util.Enumeration;
import java.util.List;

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
    public Workflows getWorkflows(@Context HttpServletRequest request) {
        String requestString = parseRequest(request);
        try {
            Workflows workflows = workflowService.getWorkflows();
            log.debug("{} response: {}", requestString, workflows );
            return workflows;
        } catch (Exception e) {
            log.error("Error during get workflows", e);
            log.debug("{} failed due to: {}", requestString, e.getMessage());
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

        String requestString = parseRequest(request);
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

            log.debug("{} workflowId: {} ~ attributeId: {} ~ appRefId: {} ~ limit: {} ~ offset: {} ~ searchText: {} ~ locale: {} ~ previousSelections: {} ~ adminSelections: {} ~ response: {}",
                requestString, workflowId, attributeId, appRefId, limit, offset, searchText, locale, previousSelections,  adminSelections, options);

            return Response.ok(options).build();
        } catch (IllegalArgumentException ex) {
            log.error("Error while fetching options: ", ex);
            log.debug("{} workflowId: {} ~ attributeId: {} ~ appRefId: {} ~ limit: {} ~ offset: {} ~ searchText: {}. locale: {} ~ previousSelections: {} ~ adminSelections: {} ~ failed due to: {}",
                requestString, workflowId, attributeId, appRefId, limit, offset, searchText, locale, previousSelections,  adminSelections, Collections.singletonList(ex.getMessage()));
            throw new WebApplicationException(ex.getMessage(), Response.status(Response.Status.BAD_REQUEST).build());
        } catch (Exception ex) {
            log.error("Error while fetching options: ", ex);
            log.debug("{} workflowId: {} ~ attributeId: {} ~ appRefId: {} ~ limit: {} ~ offset: {} ~ searchText: {}. locale: {} ~ previousSelections: {} ~ adminSelections: {} ~ failed due to: {}",
                requestString, workflowId, attributeId, appRefId, limit, offset, searchText, locale, previousSelections,  adminSelections, ex.getMessage());
            throw new WebApplicationException(ex.getMessage(), Response.status(Response.Status.INTERNAL_SERVER_ERROR).build());
        }


    }

    @POST
    @Path("/validateSelection")
    public Response validateSelection(@Context HttpServletRequest request,
                                      @QueryParam("adminSelections") String adminSelections,
                                      @QueryParam("appRefId") String appRefId,
                                      @QueryParam("useOptionName") Boolean useOptionName,
                                      ValidationRequest validationRequest) {
        String requestString = parseRequest(request);
        try {
            boolean useOptName = useOptionName == null ? false : useOptionName;
            ValidationResponse validationResponse = optionsService.validateSelections(Utils.getToken(request), Utils.getCurrentUser(request),
                adminSelections, useOptName, validationRequest);
            log.debug("{} adminSelections: {} ~ appRefId: {} ~ useOptionName: {} ~ validationRequest: {} ~ useOptName: {} ~ response: {}",
                requestString, adminSelections, appRefId, useOptionName, validationRequest, useOptName, validationResponse);
            return Response.ok(validationResponse).build();
        } catch (WebApplicationException ex) {
            // If the exception already contains a response, propagate it
            throw ex;
        } catch (SecurityException ex) {
            log.error("Forbidden error during validation.", ex);
            log.debug("{} adminSelections: {} ~ appRefId: {} ~ useOptionName: {} ~ validationRequest: {} ~ failed due to: {}",
                requestString, adminSelections, appRefId, useOptionName, validationRequest, ex.getMessage());
            Response errorResponse = Response.status(Response.Status.FORBIDDEN)
                .entity(ErrorResponse.builder().errors(Collections.singletonList("invalidIvuser")).build())
                .build();
            throw new WebApplicationException(errorResponse);
        } catch (Exception ex) {
            log.error("Error during validation.", ex);
            log.debug("{} adminSelections: {} ~ appRefId: {} ~ useOptionName: {} ~ validationRequest: {} ~ failed due to: {}",
                requestString, adminSelections, appRefId, useOptionName, validationRequest, ex.getMessage());
            // Build the selection error response for 400
            SelectionError selectionError = new SelectionError(
                "option, attribute, workflow", // errorType
                "customer", // errorId
                "This customer has not been onboarded." // errorMessage
            );
            SelectionErrorResponse selectionErrorResponse = SelectionErrorResponse.builder()
                .selectionErrors(Collections.singletonList(selectionError))
                .build();
            Response errorResponse = Response.status(Response.Status.BAD_REQUEST)
                .entity(selectionErrorResponse)
                .build();
            throw new WebApplicationException(errorResponse);
        }

    }

    @GET
    @Path("/users/")
    public Users getManagedUsers(@Context HttpServletRequest request,
                                 @QueryParam("adminSelections") String adminSelections,
                                 @QueryParam("appRefId") String appRefId) {
        String requestString = parseRequest(request);
        try {
            Users users = userMgmtService.getAllManagedUsers(Utils.getToken(request), Utils.getCurrentUser(request), adminSelections);
            log.debug("{} adminSelections: {} ~ appRefId: {} response: {}", requestString, adminSelections, appRefId, users);
            return users;
        } catch (Exception ex) {
            log.error("Error during validation.", ex);
            Response errorResponse = Response.status(Response.Status.BAD_REQUEST)
                .entity(ErrorResponse.builder().errors(Collections.singletonList(ex.getMessage())).build())
                .build();
            log.debug("{} adminSelections: {} ~ appRefId: {} failed due to: {}",
                requestString, adminSelections, appRefId, ex.getMessage());
            throw new WebApplicationException(errorResponse);
        }
    }

    @GET
    @Path("/users/{userId}")
    public UserSelections getUserSelections(@Context HttpServletRequest request,
                                            @QueryParam("adminSelections") String adminSelections,
                                            @QueryParam("appRefId") String appRefId,
                                            @PathParam("userId") String userId) {
        String requestString = parseRequest(request);
        Response errorResponse = null;
        try {
            UserSelections userSelections = userMgmtService.getUserSelections(Utils.getToken(request), Utils.getCurrentUser(request), adminSelections, appRefId, userId);
            log.debug("{} adminSelections: {} ~ appRefId: {} ~ userId: {} ~ response: {}",
                requestString, adminSelections, appRefId, userId, userSelections);
            return userSelections;
        } catch (NotFoundException ex) {
            log.error("User not found error.", ex);
            errorResponse = Response.status(Response.Status.NOT_FOUND)
                .entity(ErrorResponse.builder().errors(Collections.singletonList("userNotFound")).build())
                .build();
            log.debug("{} adminSelections: {} ~ appRefId: {} ~ userId: {} ~ failed due to: {}",
                requestString, adminSelections, appRefId, userId, ex.getMessage());
            throw new WebApplicationException(errorResponse);
        } catch (Exception ex) {
            log.error("Bad request error while getting user selections.", ex);
            errorResponse = Response.status(Response.Status.BAD_REQUEST)
                .entity(ErrorResponse.builder().errors(Arrays.asList("userNotFound", ex.getMessage())).build())
                .build();
            log.debug("{} adminSelections: {} ~ appRefId: {} ~ userId: {} ~ failed due to: {}",
                requestString, adminSelections, appRefId, userId, ex.getMessage());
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
        String requestString = parseRequest(request);
        try {
            boolean useOptName = useOptionName == null ? false : useOptionName;
            InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
            if(userProvisioningRequest.getSelections() != null) {
                userMgmtService.addUser(loggedInUser,
                    Utils.getToken(request), Utils.getCurrentUser(request),
                    adminSelections, useOptName, userId, userProvisioningRequest);
                log.debug("add request: {} useOptionName: {} ~ useOptName: {} ~ loggedInUser: {} ~ adminSelections: {} ~ appRefId: {} ~ userId: {} ~ userProvisioningRequest: {} ~ no response",
                    requestString, useOptionName, useOptName, loggedInUser, adminSelections, appRefId, userId,  userProvisioningRequest);
            }
            else {
                userMgmtService.updateUserProfile(Utils.getToken(request), Utils.getCurrentUser(request),
                    adminSelections, useOptName, userId, userProvisioningRequest);
                log.debug("update request: {} useOptionName: {} ~ useOptName: {} ~ loggedInUser: {} ~ adminSelections: {} ~ appRefId: {} ~ userId: {} ~ userProvisioningRequest: {} ~ no response",
                    requestString, useOptionName, useOptName, loggedInUser, adminSelections, appRefId, userId,  userProvisioningRequest);
            }
            return Response.ok().build();
        } catch (NotFoundException ex) {
            log.error("User not found during user upsert.", ex);
            Response errorResponse = Response.status(Response.Status.NOT_FOUND)
                .entity(ErrorResponse.builder().errors(Collections.singletonList("userNotFound")).build())
                .build();
            log.debug("{} useOptionName: {} ~ adminSelections: {} ~ appRefId: {} ~ userId: {} ~ userProvisioningRequest: {} ~ failed due to: {}",
                requestString, useOptionName, adminSelections, appRefId, userId,  userProvisioningRequest, ex.getMessage());
            throw new WebApplicationException(errorResponse);
        } catch (Exception ex) {
            log.error("Error during user upsert.", ex);
            Response errorResponse = Response.status(Response.Status.BAD_REQUEST)
                .entity(ErrorResponse.builder().errors(Collections.singletonList(ex.getMessage())).build())
                .build();
            log.debug("{} useOptionName: {} ~ adminSelections: {} ~ appRefId: {} ~ userId: {} ~ userProvisioningRequest: {} ~ failed due to: {}",
                requestString, useOptionName, adminSelections, appRefId, userId,  userProvisioningRequest, ex.getMessage());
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
        String requestString = parseRequest(request);
        try {
            boolean useOptName = useOptionName == null ? false : useOptionName;
            userMgmtService.addNewSelections(Utils.getToken(request), Utils.getCurrentUser(request),
                adminSelections, userId, useOptName, provisioningRequest);
            log.debug("{} useOptionName: {} ~ useOptName: {} ~ adminSelections: {} ~ userId: {} ~ provisioningRequest: {} ~ no response",
                requestString, useOptionName, useOptName, adminSelections, userId,  provisioningRequest);
            return Response.ok().build();
        } catch (Exception ex) {
            log.error("Error while adding selections to user.", ex);
            // Build the error response for 400
            List<String> errors = Arrays.asList(
                "userNotFound",
                "invalidSelections",
                ex.getMessage()
            );
            // Dummy errorSelections, replace with real values if available from provisioningRequest
            ErrorSelectionAttribute errorAttribute = ErrorSelectionAttribute.builder()
                .attributeId("string")
                .options(Collections.singletonList("string"))
                .build();
            ErrorSelection errorSelection = ErrorSelection.builder()
                .appRefId("string")
                .workflowId("string")
                .attributes(Collections.singletonList(errorAttribute))
                .build();
            AddSelectionsErrorResponse errorResponseBody = AddSelectionsErrorResponse.builder()
                .errors(errors)
                .errorSelections(Collections.singletonList(errorSelection))
                .build();
            Response errorResponse = Response.status(Response.Status.BAD_REQUEST)
                .entity(errorResponseBody)
                .build();
            log.debug("{} useOptionName: {} ~ adminSelections: {} ~ userId: {} ~ provisioningRequest: {} ~ failed due to: {}",
                requestString, useOptionName, adminSelections, userId, provisioningRequest, ex.getMessage());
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
                                    @PathParam("userId") String userLoginName ,
                                    ProvisioningModificationRequest provisioningModificationRequest ){
        //modify or replace one or more existing provisioning selections .
        String requestString = parseRequest(request);
        try {
            boolean useOptName = useOptionName == null ? false : useOptionName;
            InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
            userMgmtService.modifySelection(Utils.getToken(request), Utils.getCurrentUser(request),
                adminSelections, useOptName, userLoginName, loggedInUser, provisioningModificationRequest);
            log.debug("{} useOptionName: {} ~ useOptName: {} ~ loggedInUser: {} ~ adminSelections: {} ~ userId: {} ~ provisioningModificationRequest: {} ~ no response",
                requestString, useOptionName, useOptName, loggedInUser, adminSelections, userLoginName,  provisioningModificationRequest);
            return Response.ok().build();
        } catch (Exception ex) {
            log.error("Error while Modifying user.", ex);

            // Build error response in expected format
            ErrorResponse errorResponse = ErrorResponse.builder()
                .errors(Collections.singletonList(ex.getMessage()))
                .errorSelection(provisioningModificationRequest.getNewSelections()) // Add the selections that caused the error
                .build();

            Response response = Response.status(Response.Status.BAD_REQUEST)
                .entity(errorResponse)
                .build();

            log.debug("{} useOptionName: {} ~ adminSelections: {} ~ userId: {} ~ provisioningModificationRequest: {} ~ failed due to: {}",
                requestString, useOptionName, adminSelections, userLoginName, provisioningModificationRequest, ex.getMessage());
            throw new WebApplicationException(response);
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
        String requestString = parseRequest(request);
        try {
            boolean useOptName = useOptionName == null ? false : useOptionName;
            userMgmtService.deleteSelections(Utils.getToken(request), Utils.getCurrentUser(request), adminSelections, userId, useOptName, deprovisioningRequest);
            log.debug("{} useOptionName: {} ~ useOptName: {} ~ adminSelections: {} ~ userId: {} ~ deprovisioningRequest: {} ~ no response",
                requestString, useOptionName, useOptName, adminSelections, userId,  deprovisioningRequest);
            return Response.ok(DeprovisioningResponse.builder().userDeprovisioned(true).build()).build();
        } catch (Exception ex) {
            log.error("Error while deleting selections to user.", ex);
            Response errorResponse = Response.status(Response.Status.BAD_REQUEST)
                .entity(ErrorResponse.builder().errors(Arrays.asList(ex.getMessage(), deprovisioningRequest)).build())
                .build();
            log.debug("{} useOptionName: {} ~ adminSelections: {} ~ userId: {} ~ deprovisioningRequest: {} ~ failed due to: {}",
                requestString, useOptionName, adminSelections, userId,  deprovisioningRequest, ex.getMessage());
            throw new WebApplicationException(errorResponse);
        }
    }

    private final List<String> IGNORED_HEADERS = List.of("Authorization", "Accept", "Content-Type", "Connection", "Cache-Control", "Expires", "Accept-Encoding");
    private String parseRequest(HttpServletRequest request) {
        StringBuilder sb = new StringBuilder();
        try {
            sb.append("Method: ").append(request.getMethod()).append(" ~ ");
            sb.append("Url: ").append(request.getRequestURL().toString()).append(" ~ ");
            sb.append("Query String: ").append(request.getQueryString()).append(" ~ ");
        } catch (Exception ex) {
            sb.append("Unable to get request details - ").append(ex.getMessage()).append(" ~ ");
        }
        try {
            Enumeration<String> headerNames = request.getHeaderNames();
            while (headerNames.hasMoreElements()) {
                String headerName = headerNames.nextElement();
                if (!IGNORED_HEADERS.contains(headerName)) {
                    String headerValue = request.getHeader(headerName);
                    sb.append(headerName).append(": ").append(headerValue).append(" ~ ");
                }
            }
        } catch (Exception ex) {
            sb.append("Unable to get headers from the request - ").append(ex.getMessage());
        }
        return sb.toString();
    }

}

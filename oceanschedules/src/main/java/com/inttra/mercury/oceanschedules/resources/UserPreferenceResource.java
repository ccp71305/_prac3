package com.inttra.mercury.oceanschedules.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.oceanschedules.exception.MercuryOSServiceException;
import com.inttra.mercury.oceanschedules.persistence.userData.model.UserPreference;
import com.inttra.mercury.oceanschedules.service.UserPreferenceService;
import java.io.IOException;
import java.util.Optional;
import jakarta.annotation.security.RolesAllowed;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import lombok.extern.slf4j.Slf4j;

/**
 * @swaggerNotes 'implicitParam' notation - name|dataType|paramType|required|defaultValue|minValue|maxValue|allowableValues|allowMultiple|description
 * 'responseMessage' notation - statusCode message `object
 */
@Path("/user-preferences")
@Slf4j
public class UserPreferenceResource {

    private UserPreferenceService userPreferenceService;

    @Inject
    public UserPreferenceResource(UserPreferenceService userPreferenceService) {
        this.userPreferenceService = userPreferenceService;
    }

    /**
     * Retrieve ocean schedules search preference information
     *
     * @authorization required
     * @scope OCEANSCHEDULE_USER
     * @responseMessage 200 User's ocean schedules preferences returned
     * @responseType com.inttra.mercury.oceanschedules.persistence.userData.model.UserPreference
     * @responseMessage 400 Invalid parameters passed `com.inttra.mercury.oceanschedules.exception.OSExceptionResponse
     * @responseMessage 401 User is unauthorized `com.inttra.mercury.oceanschedules.exception.OSExceptionResponse
     * @responseMessage 403 User is forbidden `com.inttra.mercury.oceanschedules.exception.OSExceptionResponse
     * @responseMessage 500 An error has occurred `com.inttra.mercury.oceanschedules.exception.OSExceptionResponse
     */
    @GET
    @RolesAllowed({"OCEANSCHEDULE_USER"})
    @Timed
    @Produces(MediaType.APPLICATION_JSON)
    public Response get(@Context SecurityContext securityContext) {
        try {
            User user = (User) securityContext.getUserPrincipal();
            Optional<UserPreference> optionalResult = userPreferenceService.getUserPreference(user.
                    getUserId());
            if (optionalResult.isPresent()) {
                return Response.status(Response.Status.OK).entity(optionalResult.get()).build();
            }
            return Response.status(Response.Status.NO_CONTENT).build();
        } catch (IOException e) {
            log.error("Error happens when parsing json", e);
            throw new MercuryOSServiceException(
                    MercuryOSServiceException.MER_OSSVC_EX.RESOURCE_FETCH_EXCEPTION);
        }
    }

    /**
     * Update ocean schedules search preference information
     *
     * @authorization required
     * @scope OCEANSCHEDULE_USER
     * @responseMessage 204 No-Content - Preferences updated successfully
     * @responseMessage 400 Invalid parameters passed `com.inttra.mercury.oceanschedules.exception.OSExceptionResponse
     * @responseMessage 401 User is unauthorized `com.inttra.mercury.oceanschedules.exception.OSExceptionResponse
     * @responseMessage 403 User is forbidden `com.inttra.mercury.oceanschedules.exception.OSExceptionResponse
     * @responseMessage 500 An error has occurred `com.inttra.mercury.oceanschedules.exception.OSExceptionResponse
     */
    @PUT
    @RolesAllowed({"OCEANSCHEDULE_USER"})
    @Timed
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response save(@Context SecurityContext securityContext,
            @NotNull UserPreference userPreference) {
        try {
            User user = (User) securityContext.getUserPrincipal();
            userPreferenceService.saveUserPreference(userPreference, user.getUserId());
            return Response.status(Response.Status.NO_CONTENT).build();
        } catch (IOException e) {
            log.error("Exception happens when parsing json", e);
            throw new MercuryOSServiceException(
                    MercuryOSServiceException.MER_OSSVC_EX.RESOURCE_FETCH_EXCEPTION);
        }
    }
}

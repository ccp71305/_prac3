package com.inttra.mercury.oceanschedules.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.oceanschedules.exception.MercuryOSServiceException;
import com.inttra.mercury.oceanschedules.persistence.userData.model.LocationSearch;
import com.inttra.mercury.oceanschedules.service.RecentSearchService;
import java.io.IOException;
import java.util.Date;
import java.util.List;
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
@Path("/recentsearches")
@Slf4j
public class RecentSearchResource {

    private RecentSearchService recentSearchService;

    @Inject
    public RecentSearchResource(RecentSearchService recentSearchService) {
        this.recentSearchService = recentSearchService;
    }

    /**
     * Retrieve the 12 most recent search criteria made against the schedule resource
     *
     * @param securityContext
     * @authorization required
     * @scope OCEANSCHEDULE_USER
     * @responseMessage 200 List of recent searches returned
     * @responseType java.util.List<com.inttra.mercury.oceanschedules.persistence.userData.model.LocationSearch>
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
            List<LocationSearch> result = recentSearchService.getRecentSearch(user.getUserId());
            return Response.status(Response.Status.OK).entity(result).build();
        } catch (IOException e) {
            log.error("Error happens when parsing json", e);
            throw new MercuryOSServiceException(
                    MercuryOSServiceException.MER_OSSVC_EX.RESOURCE_FETCH_EXCEPTION);
        }
    }

    /**
     * Store search criteria to your 12 most recent searches list
     *
     * @param securityContext
     * @param locationSearch
     * @authorization required
     * @scope OCEANSCHEDULE_USER
     * @responseMessage 204 No Content
     * @responseMessage 400 Invalid parameters passed `com.inttra.mercury.oceanschedules.exception.OSExceptionResponse
     * @responseMessage 401 User is unauthorized `com.inttra.mercury.oceanschedules.exception.OSExceptionResponse
     * @responseMessage 403 Invalid parameters passed `com.inttra.mercury.oceanschedules.exception.OSExceptionResponse
     * @responseMessage 500 An error has occurred `com.inttra.mercury.oceanschedules.exception.OSExceptionResponse
     */
    @PUT
    @RolesAllowed({"OCEANSCHEDULE_USER"})
    @Timed
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response save(@Context SecurityContext securityContext,
            @NotNull LocationSearch locationSearch) {
        try {
            User user = (User) securityContext.getUserPrincipal();
            locationSearch.setUpdateTimestamp(new Date());
            recentSearchService.saveRecentLocationSearch(locationSearch, user.getUserId());
            return Response.status(Response.Status.NO_CONTENT).build();
        } catch (IOException e) {
            log.error("Exception happens when parsing json", e);
            throw new MercuryOSServiceException(
                    MercuryOSServiceException.MER_OSSVC_EX.RESOURCE_FETCH_EXCEPTION);
        }
    }

}

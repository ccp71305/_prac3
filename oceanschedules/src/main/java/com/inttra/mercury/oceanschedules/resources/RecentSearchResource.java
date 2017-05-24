package com.inttra.mercury.oceanschedules.resources;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.authentication.User;
import com.inttra.mercury.oceanschedules.exception.MercuryOSServiceException;
import com.inttra.mercury.oceanschedules.rto.LocationSearch;
import com.inttra.mercury.oceanschedules.service.RecentSearchService;
import lombok.extern.slf4j.Slf4j;

import javax.validation.constraints.NotNull;
import javax.ws.rs.*;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.SecurityContext;
import java.io.IOException;
import java.util.Date;
import java.util.List;

@Singleton
@Path("/recentsearches")
@Slf4j
public class RecentSearchResource {

    private RecentSearchService recentSearchService;

    @Inject
    public RecentSearchResource(RecentSearchService recentSearchService) {
        this.recentSearchService = recentSearchService;
    }

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response get(@Context SecurityContext securityContext) {
        try {
            User user = (User) securityContext.getUserPrincipal();
            List<LocationSearch> result = recentSearchService.getRecentSearch(user.getUserId());
            return Response.status(Response.Status.OK).entity(result).build();
        } catch (IOException e) {
            log.error("Error happens when parsing json", e);
            throw new MercuryOSServiceException(MercuryOSServiceException.MER_OSSVC_EX.RESOURCE_FETCH_EXCEPTION);
        }
    }

    @PUT
    @Path("/save")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response save(@Context SecurityContext securityContext, @NotNull LocationSearch locationSearch) {
        try {
            User user = (User) securityContext.getUserPrincipal();
            locationSearch.setUpdateTimestamp(new Date());
            recentSearchService.saveRecentLocationSearch(locationSearch, user.getUserId());
            return Response.status(Response.Status.OK).build();
        } catch (IOException e) {
            log.error("Exception happens when parsing json", e);
            throw new MercuryOSServiceException(MercuryOSServiceException.MER_OSSVC_EX.RESOURCE_FETCH_EXCEPTION);
        }
    }

}

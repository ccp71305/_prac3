package com.inttra.mercury.oceanschedules.resources;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.authentication.User;
import com.inttra.mercury.oceanschedules.rto.LocationSearch;
import com.inttra.mercury.oceanschedules.domain.SearchType;
import com.inttra.mercury.oceanschedules.service.RecentSearchService;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.*;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.SecurityContext;
import java.io.IOException;
import java.util.Date;
import java.util.List;

@Singleton
@Path("/oceanschedules/recentsearches")
@Slf4j
public class RecentSearchResource {

    private RecentSearchService recentSearchService;

    @Inject
    public RecentSearchResource(RecentSearchService recentSearchService) {
        this.recentSearchService = recentSearchService;
    }

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response get(@NonNull @Context SecurityContext securityContext,
                        @NonNull @QueryParam("searchType") SearchType searchType) {
        try {
            User user = (User) securityContext.getUserPrincipal();
            List<LocationSearch> result = recentSearchService.getRecentSearch(user.getUserId(), searchType);
            return Response.status(Response.Status.OK).entity(result).build();
        } catch (IOException e) {
            log.error("Error happens when parsing json", e);
            throw new WebApplicationException(Response.Status.INTERNAL_SERVER_ERROR);
        }
    }

    @PUT
    @Path("/location/save")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response save(@NonNull @Context SecurityContext securityContext,
            @NonNull LocationSearch locationSearch) {
        try {
            User user = (User) securityContext.getUserPrincipal();
            locationSearch.setUpdateTimestamp(new Date());
            recentSearchService.saveRecentLocationSearch(locationSearch, user.getUserId());
            return Response.status(Response.Status.OK).build();
        } catch (IOException e) {
            log.error("Exception happens when parsing json", e);
            throw new WebApplicationException(Response.Status.INTERNAL_SERVER_ERROR);
        }
    }

}

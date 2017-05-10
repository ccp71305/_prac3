package com.inttra.mercury.oceanschedules.resources;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.oceanschedules.domain.LocationSearch;
import com.inttra.mercury.oceanschedules.domain.SearchType;
import com.inttra.mercury.oceanschedules.service.RecentSearchService;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import lombok.val;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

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
    public Response get(@NonNull @QueryParam("userId") Integer userId,
                        @NonNull @QueryParam("searchType") SearchType searchType) {
        val result = recentSearchService.getRecentSearch(userId, searchType);
        return Response.status(Response.Status.OK).entity(result).build();
    }

    @PUT
    @Path("/location/save")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response save(@NonNull LocationSearch locationSearch,
                         @NonNull @QueryParam("userId") Integer userId) {
        recentSearchService.saveRecentLocationSearch(locationSearch, userId);
        return Response.status(Response.Status.OK).build();
    }

}

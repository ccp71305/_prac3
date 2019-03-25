package com.inttra.mercury.rates.api.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.inttra.mercury.rates.api.application.queries.getsearchhistory.GetSearchHistoryQuery;
import com.inttra.mercury.rates.api.application.queries.getsearchhistory.GetSearchHistoryQueryHandler;
import com.inttra.mercury.rates.api.application.queries.getsearchhistory.SearchHistoryDto;
import com.inttra.mercury.rates.commons.infrastructure.RateOwnerContext;
import com.inttra.mercury.rates.commons.infrastructure.RateOwnerContextFactory;
import com.inttra.mercury.rates.commons.infrastructure.tenancy.NetworkRateOwnerContextFactory;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.SecurityContext;

@Path("/")
@Slf4j
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class RateSearchHistoryResource {
    private final GetSearchHistoryQueryHandler getSearchHistoryQueryHandler;
    private final RateOwnerContextFactory rateOwnerContextFactory;

    @Inject
    public RateSearchHistoryResource(GetSearchHistoryQueryHandler getSearchHistoryQueryHandler,
                                     RateOwnerContextFactory rateOwnerContextFactory) {
        this.getSearchHistoryQueryHandler = getSearchHistoryQueryHandler;
        this.rateOwnerContextFactory = rateOwnerContextFactory;
    }

    @GET
    @Timed
    @Path("/search/history")
    public SearchHistoryDto searchHistory(@Context SecurityContext securityContext) {
        try {
            RateOwnerContext context = rateOwnerContextFactory.createContext(securityContext.getUserPrincipal());
            SearchHistoryDto searchHistory = getSearchHistoryQueryHandler.handle(
                    GetSearchHistoryQuery.builder()
                            .rateOwnerContext(context)
                            .build());
            return searchHistory;
        } catch (NetworkRateOwnerContextFactory.UnableObtainRateOwnerContextException ex) {
            log.error("searchHistory", ex);
            throw new WebApplicationException(ex, Response.Status.UNAUTHORIZED);
        }
    }
}

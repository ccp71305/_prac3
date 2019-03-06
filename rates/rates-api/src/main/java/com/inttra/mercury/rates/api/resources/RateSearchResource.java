package com.inttra.mercury.rates.api.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.inttra.mercury.rates.api.application.RateSearchService;
import com.inttra.mercury.rates.api.application.queries.getsearchhistory.GetSearchHistoryQuery;
import com.inttra.mercury.rates.api.application.queries.getsearchhistory.GetSearchHistoryQueryHandler;
import com.inttra.mercury.rates.api.application.queries.getsearchhistory.SearchHistoryDto;
import com.inttra.mercury.rates.api.resources.response.RatesSearchResponse;
import com.inttra.mercury.rates.commons.domain.model.CanonicalRate;
import com.inttra.mercury.rates.commons.infrastructure.RateOwnerContext;
import com.inttra.mercury.rates.commons.infrastructure.RateOwnerContextFactory;
import com.inttra.mercury.rates.commons.infrastructure.tenancy.NetworkRateOwnerContextFactory;
import io.dropwizard.jersey.jsr310.LocalDateParam;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.SecurityContext;
import java.util.List;

@Path("/")
@Slf4j
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@Api(value = "Rates Search API")
public class RateSearchResource {
    private final RateSearchService rateSearchService;
    private final RateOwnerContextFactory rateOwnerContextFactory;
    private final GetSearchHistoryQueryHandler getSearchHistoryQueryHandler;

    @Inject
    public RateSearchResource(
            RateSearchService rateSearchService,
            RateOwnerContextFactory rateOwnerContextFactory,
            GetSearchHistoryQueryHandler getSearchHistoryQueryHandler) {
        this.rateSearchService = rateSearchService;
        this.rateOwnerContextFactory = rateOwnerContextFactory;
        this.getSearchHistoryQueryHandler = getSearchHistoryQueryHandler;
    }

    @GET
    @Path("/search")
    @Timed
    public RatesSearchResponse search(
            @Context SecurityContext securityContext,
            @QueryParam("origin") String originUnloc,
            @QueryParam("destination") String destinationUnloc,
            @QueryParam("effectiveFrom") LocalDateParam effectiveFrom,
            @QueryParam("effectiveUntil") LocalDateParam effectiveUntil) {
        if (effectiveFrom == null || effectiveUntil == null) {
            throw new WebApplicationException("effectiveFrom and effectiveUntil are required in format e.g. 2018-09-20",
                    Response.Status.BAD_REQUEST);
        }
        if (effectiveFrom.get().isAfter(effectiveUntil.get())) {
            throw new WebApplicationException("effectiveFrom should be before or equal effectiveUntil",
                    Response.Status.BAD_REQUEST);
        }

        RateOwnerContext context = rateOwnerContextFactory.createContext(securityContext.getUserPrincipal());
        List<CanonicalRate> rates = rateSearchService.search(context, originUnloc, destinationUnloc,
                effectiveFrom.get(), effectiveUntil.get());
        return RatesSearchResponse.builder()
                .rates(rates)
                .build();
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
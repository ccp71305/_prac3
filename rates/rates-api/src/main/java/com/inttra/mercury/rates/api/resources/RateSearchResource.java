package com.inttra.mercury.rates.api.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.inttra.mercury.rates.api.application.RateSearchService;
import com.inttra.mercury.rates.api.resources.response.RatesSearchResponse;
import com.inttra.mercury.rates.commons.domain.model.CanonicalRate;
import com.inttra.mercury.rates.commons.infrastructure.RateOwnerContext;
import com.inttra.mercury.rates.commons.infrastructure.RateOwnerContextFactory;
import io.dropwizard.jersey.jsr310.LocalDateParam;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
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
@Api(value = "Rate Search API")
public class RateSearchResource {
    private final RateSearchService rateSearchService;
    private final RateOwnerContextFactory rateOwnerContextFactory;

    @Inject
    public RateSearchResource(
            RateSearchService rateSearchService,
            RateOwnerContextFactory rateOwnerContextFactory) {
        this.rateSearchService = rateSearchService;
        this.rateOwnerContextFactory = rateOwnerContextFactory;
    }

    @GET
    @Path("/search")
    @Timed
    @ApiOperation("Search for all rates between two locations within a certain validity period")
    public RatesSearchResponse search(
            @Context SecurityContext securityContext,
            @ApiParam(value = "Origin upper-case UNLOCODE e.g. BEANR") @QueryParam("origin") String originUnloc,
            @ApiParam(value = "Destination upper-case UNLOCODE e.g. USNYC") @QueryParam("destination") String destinationUnloc,
            @ApiParam(value = "Valid from date e.g. 2018-09-20", required = true)
            @QueryParam("effectiveFrom")
                    LocalDateParam effectiveFrom,
            @ApiParam(value = "Valid till date e.g. 2018-09-21", required = true)
            @QueryParam("effectiveUntil")
                    LocalDateParam effectiveUntil) {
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
}
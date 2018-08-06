package com.inttra.mercury.rates.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.inttra.mercury.rates.application.RateSearchService;
import com.inttra.mercury.rates.domain.model.CanonicalRate;
import com.inttra.mercury.rates.resources.response.RatesSearchResponse;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;

import javax.validation.constraints.NotNull;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.SecurityContext;
import java.util.List;

@Path("/")
@Slf4j
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@Api(value = "Rates Search API")
public class RateSearchResource {
    private final RateSearchService rateSearchService;

    @Inject
    public RateSearchResource(RateSearchService rateSearchService) {
        this.rateSearchService = rateSearchService;
    }

    @GET
    @Path("/search")
    @Timed
    public RatesSearchResponse search(
            @Context SecurityContext securityContext,
            @NotNull @QueryParam("origin") Integer originLocationId,
            @NotNull @QueryParam("destination") Integer destinationLocationId,
            @NotNull @QueryParam("effectiveDate") String effectiveDate,
            @NotNull @QueryParam("expirationDate") String expirationDate) {
        List<CanonicalRate> rates = rateSearchService.search(originLocationId, destinationLocationId, effectiveDate, expirationDate);
        return RatesSearchResponse.builder()
                .rates(rates)
                .build();
    }
}
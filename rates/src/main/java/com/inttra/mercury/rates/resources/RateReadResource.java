package com.inttra.mercury.rates.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.inttra.mercury.rates.application.RateReadService;
import com.inttra.mercury.rates.domain.model.CanonicalRate;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;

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
@Api(value = "Rate read API")
public class RateReadResource {
    private final RateReadService rateReadService;
    @Inject
    public RateReadResource(RateReadService rateReadService) {
        this.rateReadService = rateReadService;
    }
    @GET
    @Path("/search")
    @Timed
    public List<CanonicalRate> search(
            @Context SecurityContext securityContext,
            @QueryParam("origin") Integer originLocationId,
            @QueryParam("destination") Integer destinationLocationId,
            @QueryParam("effectiveDate") String effectiveDate,
            @QueryParam("expirationDate") String expirationDate) {
            return rateReadService.search(originLocationId, destinationLocationId, effectiveDate, expirationDate);
    }
}
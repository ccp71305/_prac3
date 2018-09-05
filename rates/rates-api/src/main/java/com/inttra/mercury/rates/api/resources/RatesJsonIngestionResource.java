package com.inttra.mercury.rates.api.resources;


import com.google.inject.Inject;
import com.inttra.mercury.rates.api.application.RateApiService;
import com.inttra.mercury.rates.commons.api.v1.Rates;
import com.inttra.mercury.rates.commons.domain.model.CanonicalRate;
import com.inttra.mercury.rates.commons.infrastructure.RateOwnerContext;
import com.inttra.mercury.rates.commons.infrastructure.RateOwnerContextFactory;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.Consumes;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.SecurityContext;
import java.util.List;

@Path("/import/json")
@Slf4j
@Api("Rates JSON Ingestion API")
public class RatesJsonIngestionResource {
    private final RateOwnerContextFactory rateOwnerContextFactory;
    private final RateApiService rateApiService;

    @Inject
    public RatesJsonIngestionResource(RateOwnerContextFactory rateOwnerContextFactory, RateApiService rateApiService) {
        this.rateOwnerContextFactory = rateOwnerContextFactory;
        this.rateApiService = rateApiService;
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public List<CanonicalRate> save(@Context SecurityContext securityContext, @ApiParam Rates rates) {
        RateOwnerContext rateOwnerContext = rateOwnerContextFactory.createContext(securityContext.getUserPrincipal());
        return rateApiService.saveRates(rateOwnerContext, rates.getRateItem());
    }
}

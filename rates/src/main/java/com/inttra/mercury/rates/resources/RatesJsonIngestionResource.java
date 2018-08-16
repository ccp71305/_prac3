package com.inttra.mercury.rates.resources;


import com.google.inject.Inject;
import com.inttra.mercury.rates.api.v1.Rates;
import com.inttra.mercury.rates.application.RateApplicationService;
import com.inttra.mercury.rates.domain.model.CanonicalRate;
import com.inttra.mercury.rates.infrastructure.RateOwnerContext;
import com.inttra.mercury.rates.infrastructure.RateOwnerContextFactory;
import io.swagger.annotations.Api;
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
    private final RateApplicationService rateApplicationService;

    @Inject
    public RatesJsonIngestionResource(RateOwnerContextFactory rateOwnerContextFactory, RateApplicationService rateApplicationService) {
        this.rateOwnerContextFactory = rateOwnerContextFactory;
        this.rateApplicationService = rateApplicationService;
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public List<CanonicalRate> save(@Context SecurityContext securityContext, Rates rates) {
        RateOwnerContext rateOwnerContext = rateOwnerContextFactory.createContext(securityContext.getUserPrincipal());
        return rateApplicationService.saveRates(rateOwnerContext, rates.getRateItem());
    }
}

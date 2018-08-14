package com.inttra.mercury.rates.resources;


import com.inttra.mercury.rates.api.v1.Rates;
import com.inttra.mercury.rates.application.RateApplicationService;
import com.inttra.mercury.rates.domain.model.CanonicalRate;
import com.inttra.mercury.rates.infrastructure.RateOwnerContext;
import com.inttra.mercury.rates.infrastructure.RateOwnerContextFactory;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import javax.ws.rs.Consumes;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.SecurityContext;
import java.util.List;

@Path("/import/xml")
@Slf4j
@Api(value = "Rates Xml Ingestion API")
public class RatesXmlIngestionResource {
    private final RateOwnerContextFactory rateOwnerContextFactory;
    private final RateApplicationService rateApplicationService;

    @Inject
    public RatesXmlIngestionResource(RateOwnerContextFactory rateOwnerContextFactory, RateApplicationService rateApplicationService) {
        this.rateOwnerContextFactory = rateOwnerContextFactory;
        this.rateApplicationService = rateApplicationService;
    }

    @POST
    @Produces(MediaType.APPLICATION_XML)
    @Consumes(MediaType.APPLICATION_XML)
    public List<CanonicalRate> importXmlRates(@Context SecurityContext securityContext, Rates rates) {
        RateOwnerContext rateOwnerContext = rateOwnerContextFactory.createContext(securityContext.getUserPrincipal());
        return rateApplicationService.saveRates(rateOwnerContext, rates.getRateItem());
    }
}

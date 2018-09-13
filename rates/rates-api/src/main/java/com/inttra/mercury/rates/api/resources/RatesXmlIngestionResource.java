package com.inttra.mercury.rates.api.resources;


import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import com.inttra.mercury.rates.api.application.RateApiService;
import com.inttra.mercury.rates.commons.api.v1.Rates;
import com.inttra.mercury.rates.commons.domain.model.CanonicalRate;
import com.inttra.mercury.rates.commons.infrastructure.RateOwnerContext;
import com.inttra.mercury.rates.commons.infrastructure.RateOwnerContextFactory;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import javax.ws.rs.BadRequestException;
import javax.ws.rs.Consumes;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.SecurityContext;
import java.io.IOException;
import java.util.List;

@Path("/import/xml")
@Slf4j
@Api(value = "Rates Xml Ingestion API")
public class RatesXmlIngestionResource {
    private final RateOwnerContextFactory rateOwnerContextFactory;
    private final RateApiService rateApiService;
    private final XmlMapper xmlMapper;

    @Inject
    public RatesXmlIngestionResource(RateOwnerContextFactory rateOwnerContextFactory, RateApiService rateApiService, XmlMapper xmlMapper) {
        this.rateOwnerContextFactory = rateOwnerContextFactory;
        this.rateApiService = rateApiService;
        this.xmlMapper = xmlMapper;
    }

    @POST
    @Produces(MediaType.APPLICATION_XML)
    @Consumes(MediaType.APPLICATION_XML)
    public String importXmlRates(@Context SecurityContext securityContext, @ApiParam String ratesXml) {
        try {
            Rates rates = xmlMapper.readValue(ratesXml, Rates.class);
            RateOwnerContext rateOwnerContext = rateOwnerContextFactory.createContext(securityContext.getUserPrincipal());
            List<CanonicalRate> canonicalRates = rateApiService.saveRates(rateOwnerContext, rates.getRateItem());
            return xmlMapper.writeValueAsString(canonicalRates);
        } catch (IOException e) {
            log.error("Cannot parse xml", e);
            throw new BadRequestException(e);
        }
    }
}

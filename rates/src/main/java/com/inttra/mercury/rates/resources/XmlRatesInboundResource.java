package com.inttra.mercury.rates.resources;


import com.inttra.mercury.rates.api.v1.Rates;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.Consumes;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.SecurityContext;

@Path("/import")
@Slf4j
@Api(value = "Allocation/Ready to Book API")
public class XmlRatesInboundResource {

    @POST
    @Produces(MediaType.APPLICATION_XML)
    @Consumes(MediaType.APPLICATION_XML)
    public RateIngestionResponse importRates(@Context SecurityContext securityContext, Rates rates) {
        log.debug("Rates received " + rates);

        return RateIngestionResponse.builder()
                .trackingId("trackingId")
                .build();
    }
}

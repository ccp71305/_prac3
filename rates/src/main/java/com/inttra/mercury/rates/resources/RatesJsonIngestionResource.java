package com.inttra.mercury.rates.resources;


import com.inttra.mercury.rates.api.v1.Rates;
import com.inttra.mercury.rates.resources.response.RateIngestionResponse;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.Consumes;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.SecurityContext;

@Path("/json")
@Slf4j
@Api("Rates JSON Ingestion API")
public class RatesJsonIngestionResource {

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public RateIngestionResponse save(@Context SecurityContext securityContext, Rates rates) {
        try {
            log.debug("Received json rates " + rates);
        } catch (Exception ex) {
            log.error("Cannot save rate", ex);
            throw new WebApplicationException(ex.getMessage(), Response.Status.BAD_REQUEST);
        }
        return RateIngestionResponse.builder()
                .trackingId("trackingId")
                .build();
    }
}

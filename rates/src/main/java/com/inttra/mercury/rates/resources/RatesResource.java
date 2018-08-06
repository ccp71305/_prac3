package com.inttra.mercury.rates.resources;


import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import com.google.inject.Inject;
import com.inttra.mercury.rates.api.v1.Rates;
import com.inttra.mercury.rates.application.RateApplicationService;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.glassfish.jersey.media.multipart.FormDataContentDisposition;
import org.glassfish.jersey.media.multipart.FormDataParam;

import javax.ws.rs.Consumes;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.SecurityContext;
import java.io.IOException;
import java.io.InputStream;

@Path("/")
@Slf4j
@Consumes({MediaType.APPLICATION_JSON})
@Produces(MediaType.APPLICATION_JSON)
@Api(value = "Upload API")
public class RatesResource {
    private final RateApplicationService rateApplicationService;
    private final XmlMapper xmlMapper;

    @Inject
    public RatesResource(RateApplicationService rateApplicationService, XmlMapper xmlMapper) {
        this.rateApplicationService = rateApplicationService;
        this.xmlMapper = xmlMapper;
    }

    @POST
    @Path("/upload")
    @Consumes({MediaType.MULTIPART_FORM_DATA})
    public RateIngestionResponse uploadFileWithData(@Context SecurityContext securityContext,
                                                    @FormDataParam("file") InputStream fileInputStream,
                                                    @FormDataParam("file") FormDataContentDisposition cdh) {
        try {
            Rates rates = xmlMapper.readValue(fileInputStream, Rates.class);

            log.debug("Rates imported: " + rates);
        } catch (IOException e) {
            log.error("Cannot read file", e);
        } catch (Exception ex) {
            log.error("Cannot save rate", ex);
            throw new WebApplicationException(ex.getMessage(), Response.Status.BAD_REQUEST);
        }

        return RateIngestionResponse.builder()
                .trackingId("trackingId")
                .build();
    }

    @POST
    @Path("/submit")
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

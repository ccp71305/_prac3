package com.inttra.mercury.rates.resources;


import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import com.google.inject.Inject;
import com.inttra.mercury.rates.api.v1.Rates;
import com.inttra.mercury.rates.application.RateApplicationService;
import com.inttra.mercury.rates.domain.model.CanonicalRate;
import com.inttra.mercury.rates.infrastructure.RateOwnerContext;
import com.inttra.mercury.rates.infrastructure.RateOwnerContextFactory;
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
import java.util.List;

@Path("/import/file")
@Slf4j
@Consumes({MediaType.APPLICATION_JSON})
@Produces(MediaType.APPLICATION_JSON)
@Api(value = "Rates File Upload API")
public class RatesFileIngestionResource {
    private final RateOwnerContextFactory rateOwnerContextFactory;
    private final RateApplicationService rateApplicationService;
    private final XmlMapper xmlMapper;

    @Inject
    public RatesFileIngestionResource(RateOwnerContextFactory rateOwnerContextFactory, RateApplicationService rateApplicationService, XmlMapper xmlMapper) {
        this.rateOwnerContextFactory = rateOwnerContextFactory;
        this.rateApplicationService = rateApplicationService;
        this.xmlMapper = xmlMapper;
    }

    @POST
    @Consumes({MediaType.MULTIPART_FORM_DATA})
    @Produces(MediaType.APPLICATION_JSON)
    public List<CanonicalRate> uploadFileWithData(@Context SecurityContext securityContext,
                                                  @FormDataParam("file") InputStream fileInputStream,
                                                  @FormDataParam("file") FormDataContentDisposition cdh) {
        try {
            Rates rates = xmlMapper.readValue(fileInputStream, Rates.class);

            RateOwnerContext rateOwnerContext = rateOwnerContextFactory.createContext(securityContext.getUserPrincipal());
            return rateApplicationService.saveRates(rateOwnerContext, rates.getRateItem());
        } catch (IOException e) {
            log.error("Cannot read file", e);
            throw new WebApplicationException(e.getMessage(), Response.Status.INTERNAL_SERVER_ERROR);
        } catch (Exception e) {
            log.error("Cannot import rate", e);
            throw new WebApplicationException(e.getMessage(), Response.Status.BAD_REQUEST);
        }
    }
}

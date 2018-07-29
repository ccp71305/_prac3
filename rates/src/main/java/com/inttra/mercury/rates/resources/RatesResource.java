package com.inttra.mercury.rates.resources;


import com.codahale.metrics.annotation.Timed;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.rates.model.Rate;
import com.inttra.mercury.rates.services.RatesService;
import lombok.extern.slf4j.Slf4j;
import org.glassfish.jersey.media.multipart.FormDataContentDisposition;
import org.glassfish.jersey.media.multipart.FormDataParam;

import javax.validation.Valid;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.SecurityContext;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Path("/entities")
@Slf4j
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class RatesResource {

    private final RatesService ratesService;
    private final XmlMapper xmlMapper;

    @Inject
    public RatesResource(RatesService ratesService, XmlMapper xmlMapper) {
        this.ratesService = ratesService;
        this.xmlMapper = xmlMapper;
    }

    @GET
    @Timed
    public List<Rate> getAll(@Context SecurityContext securityContext, @QueryParam("from") Integer from,
                             @QueryParam("to") Integer to) {
        final User user = (User) securityContext.getUserPrincipal();


        return ratesService.getAllRates();
    }

    @GET
    @Timed
    @Path("/ports")
    public List<Rate> getbyPortPair(@Context SecurityContext securityContext, @QueryParam("pol") String pol,
                                    @QueryParam("pod") String pod) {
        final User user = (User) securityContext.getUserPrincipal();


        return ratesService.getbyPOLandPOD(pol, pod);
    }

    @POST
    @Path("/import")
    @Consumes(MediaType.APPLICATION_XML)
    @Timed
    public List<Rate> importRates(@Context SecurityContext securityContext, Rate rate) {
        final InttraPrincipal user = (InttraPrincipal) securityContext.getUserPrincipal();
        List<Rate> importedRates = ratesService.saveRates(Arrays.asList(rate));
        log.debug("Rates imported: {} of {}", importedRates.size(), 1);

        return importedRates;
    }

    @POST
    @Path("/upload")
    @Consumes({MediaType.MULTIPART_FORM_DATA})
    public List<Rate> uploadFileWithData(@Context SecurityContext securityContext,
                                         @FormDataParam("file") InputStream fileInputStream,
                                         @FormDataParam("file") FormDataContentDisposition cdh) {

        List<Rate> importedRates = new ArrayList<>();

        try {
            //TODO: temporary because we are sending one rate in file for test purpose. Later: xmlmapper read value as List
            List<Rate> rates = Arrays.asList(xmlMapper.readValue(fileInputStream, Rate.class));

            importedRates = ratesService.saveRates(rates);
            log.debug("Rates imported: {} of {}", importedRates.size(), rates.size());
        } catch (IOException e) {
            log.error("Cannot read file", e);
        } catch (Exception ex) {
            log.error("Cannot save rate", ex);
            throw new WebApplicationException(ex.getMessage(), Response.Status.BAD_REQUEST);
        }

        return importedRates;
    }

    @POST
    @Path("/submit")
    @Timed
    public Rate save(@Context SecurityContext securityContext, @Valid Rate rate) {
        final User user = (User) securityContext.getUserPrincipal();
        try {
            return ratesService.saveRate(rate);
        } catch (Exception ex) {
            log.error("Cannot save rate", ex);
            throw new WebApplicationException(ex.getMessage(), Response.Status.BAD_REQUEST);
        }
    }
}

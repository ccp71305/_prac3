package com.inttra.mercury.rates.resources;


import com.codahale.metrics.annotation.Timed;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.rates.model.Rate;
import com.inttra.mercury.resources.HttpStatus;
import io.dropwizard.jersey.jsr310.LocalDateParam;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.security.RolesAllowed;
import javax.validation.Valid;
import javax.ws.rs.Consumes;
import javax.ws.rs.DELETE;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.PUT;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.SecurityContext;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import com.inttra.mercury.rates.services.RatesService;

@Path("/rates")
@Slf4j
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class RatesResource {

    @GET
    @Timed
    public List<Rate> getAll(@Context SecurityContext securityContext, @QueryParam("from") Integer from,
                             @QueryParam("to") Integer to) {
        final User user = (User) securityContext.getUserPrincipal();

        RatesService service = new RatesService();

        return service.getAllRates();


    }
}

package com.inttra.mercury.registration.resources;

import com.codahale.metrics.annotation.Timed;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.registration.model.RegistrationDetail;
import com.inttra.mercury.registration.services.RegistrationService;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.security.RolesAllowed;
import javax.inject.Inject;
import javax.inject.Singleton;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import javax.ws.rs.Consumes;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.SecurityContext;

@Singleton
@Path("/register")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Slf4j
public class RegistrationResource {

    private RegistrationService registrationService;

    @Inject
    public RegistrationResource(RegistrationService registrationService) {
        this.registrationService = registrationService;
    }


    @POST
    @Timed
    @Path("/")
    @RolesAllowed({"REGISTRATION_EXTERNAL_USER", "REGISTRATION_EXTERNAL_USER"})
    public RegistrationDetail register(@Context SecurityContext secContxt, @NotNull @Valid RegistrationDetail registrationDetail) {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) secContxt.getUserPrincipal();
        return registrationService.register(inttraPrincipal, registrationDetail);
    }
}

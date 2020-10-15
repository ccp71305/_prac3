package com.inttra.mercury.registration.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.registration.model.RegistrationInfo;
import com.inttra.mercury.registration.service.RegistrationService;
import lombok.NonNull;
import lombok.extern.java.Log;

import javax.annotation.security.RolesAllowed;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;

@Singleton
@Path("/companyregistration")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Log
public class RegistrationResource {

    private RegistrationService registrationService;

    @Inject
    public RegistrationResource(RegistrationService registrationService) {
        this.registrationService = registrationService;
    }


    @POST
    @Path("/persistregistration")
    @Timed
    @RolesAllowed("NETWORK_ADMIN")
    public RegistrationInfo persistRegistrationInfo(@NonNull RegistrationInfo registrationInfo) {
        return registrationService.persistRegistrationInfo(registrationInfo);
    }

    @GET
    @Path("/{registrationId}")
    public Long getInttraCompanyId(@PathParam("registrationId") String registrationId) {
        return registrationService.getInttraCompanyId(registrationId);
    }


}

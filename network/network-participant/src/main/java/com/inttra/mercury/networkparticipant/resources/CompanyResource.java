package com.inttra.mercury.networkparticipant.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.networkparticipant.model.company.CompanyCreationRequest;
import com.inttra.mercury.networkparticipant.service.CompanyService;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.security.RolesAllowed;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.SecurityContext;

@Singleton
@Path("/company")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Slf4j
public class CompanyResource {

    private final CompanyService companyService;

    @Inject
    public CompanyResource(CompanyService companyService) {
        this.companyService = companyService;
    }

    @GET
    @Path("/generateinttracompanyId")
    @RolesAllowed({"NETWORK_ADMIN", "REGISTRATION_ADMIN"})
    public Long generateInttraCompanyId() {
        return companyService.getNextInttraCompanyId();
    }

    @POST
    @Path("/create")
    @Timed
    @RolesAllowed({"NETWORK_ADMIN", "REGISTRATION_ADMIN"})
    public void createCompany(@Context SecurityContext securityContext, @Valid @NotNull CompanyCreationRequest companyCreationRequest) {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        companyService.createInttraCompany(inttraPrincipal, companyCreationRequest);
        companyService.createNetworkParticipant(inttraPrincipal, companyCreationRequest);
    }


}

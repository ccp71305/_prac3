package com.inttra.mercury.networkparticipant.resources;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.networkparticipant.service.CompanyService;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantService;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;

@Singleton
@Path("/company")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Slf4j
public class CompanyResource {

    private final NetworkParticipantService networkParticipantService;
    private final CompanyService companyService;

    @Inject
    public CompanyResource(NetworkParticipantService networkParticipantService, CompanyService companyService) {
        this.networkParticipantService = networkParticipantService;
        this.companyService = companyService;
    }

    @GET
    @Path("/generateinttracompanyId")
    public Long generateInttraCompanyId() {
        return companyService.getNextInttraCompanyId();
    }
}

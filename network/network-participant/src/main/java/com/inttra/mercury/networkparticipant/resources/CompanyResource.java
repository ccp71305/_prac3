package com.inttra.mercury.networkparticipant.resources;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantService;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.Consumes;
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

    @Inject
    public CompanyResource(NetworkParticipantService networkParticipantService) {
        this.networkParticipantService = networkParticipantService;
    }
}

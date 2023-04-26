package com.inttra.mercury.providers.ebl.wavebl.registration.resource;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.providers.ebl.wavebl.registration.service.WaveBLProviderInvocationService;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.Consumes;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.SecurityContext;

@Singleton
@Path("/provider/ebl/wavebl")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Slf4j
public class WaveBLProviderInvocationResource {

    private WaveBLProviderInvocationService invocationService;

    @Inject
    public WaveBLProviderInvocationResource(WaveBLProviderInvocationService invocationService) {
        this.invocationService = invocationService;
    }

    @POST
    @Timed
    public void postWaveBLResponse(@Context SecurityContext securityContext) {
        // Todo: Add implementation
    }
}

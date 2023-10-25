package com.inttra.mercury.providers.ebl.wavebl.common.resource;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.providers.ebl.wavebl.common.model.IntegrationResponse;
import com.inttra.mercury.providers.ebl.wavebl.common.service.WaveBLResponseService;
import lombok.extern.slf4j.Slf4j;

import jakarta.annotation.security.RolesAllowed;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.SecurityContext;

import static com.inttra.mercury.util.CommonConstants.EBL_REG_UPDATES;

@Singleton
@Path("/provider/ebl/wavebl")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Slf4j
public class WaveBLResponseResource {

    private WaveBLResponseService responseService;

    @Inject
    public WaveBLResponseResource(WaveBLResponseService responseService) {
        this.responseService = responseService;
    }

    @Path("/integratedWaveBusinessUnit")
    @RolesAllowed({EBL_REG_UPDATES})
    @POST
    @Timed
    public void postWaveBLResponse(@Context SecurityContext securityContext, @Valid @NotNull IntegrationResponse integrationResponse) {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        responseService.processWaveBLResponse(inttraPrincipal, integrationResponse);
    }
}

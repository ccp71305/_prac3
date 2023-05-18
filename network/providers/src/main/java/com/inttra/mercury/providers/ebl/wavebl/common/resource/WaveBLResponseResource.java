package com.inttra.mercury.providers.ebl.wavebl.common.resource;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.providers.ebl.wavebl.common.model.IntegrationResponse;
import com.inttra.mercury.providers.ebl.wavebl.common.service.WaveBLResponseService;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.security.RolesAllowed;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import javax.ws.rs.Consumes;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.SecurityContext;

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

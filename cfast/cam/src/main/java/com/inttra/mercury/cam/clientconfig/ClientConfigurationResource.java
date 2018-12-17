package com.inttra.mercury.cam.clientconfig;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.SecurityContext;

@Path("/configuration")
@Slf4j
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@Api(value = "Client Config API")
public class ClientConfigurationResource {

    private ClientConfigurationService configurationService;

    @Inject
    public ClientConfigurationResource(ClientConfigurationService configurationService) {
        this.configurationService = configurationService;
    }

    @GET
    @Timed
    public ClientConfiguration getConfiguration(@Context SecurityContext securityContext) {
        InttraPrincipal principal = (InttraPrincipal) securityContext.getUserPrincipal();
        return configurationService.get(principal.getCompanyId())
                .orElseThrow(() -> new WebApplicationException(Response.Status.NOT_FOUND));
    }

    @POST
    @Timed
    public ClientConfiguration save(@Context SecurityContext securityContext,
                                    ClientConfiguration configuration) {
        InttraPrincipal principal = (InttraPrincipal) securityContext.getUserPrincipal();
        return configurationService.save(principal, configuration);
    }
}

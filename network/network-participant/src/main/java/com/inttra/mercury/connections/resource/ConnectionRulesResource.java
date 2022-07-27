package com.inttra.mercury.connections.resource;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.connections.model.connectionrules.ParticipantCustomFields;
import com.inttra.mercury.connections.model.connectionrules.ParticipantExcludedCountries;
import com.inttra.mercury.connections.service.ConnectionRulesService;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.security.RolesAllowed;
import javax.inject.Singleton;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.SecurityContext;

@Singleton
@Path("/connectionrules")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Slf4j
public class ConnectionRulesResource {

    private final ConnectionRulesService rulesService;

    @Inject
    public ConnectionRulesResource(final ConnectionRulesService rulesService) {
        this.rulesService = rulesService;
    }


    @GET
    @Timed
    @Path("/excludedcountries/{networkParticipantId}")
    public ParticipantExcludedCountries getExcludedCountries(@PathParam("networkParticipantId") @Valid @Positive int networkParticipantId) {
        return rulesService.getParticipantExcludedCountries(networkParticipantId);
    }

    @POST
    @Timed
    @Path("/excludedcountries/refresh")
    @RolesAllowed({"NETWORK_ADMIN", "COMPANY_USER_ADMIN"})
    public ParticipantExcludedCountries refreshExcludedCountries(@Context SecurityContext context, @Valid @NotNull ParticipantExcludedCountries pExcludedCountries) {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) context.getUserPrincipal();
        return rulesService.refreshParticipantExcludedCountries(inttraPrincipal, pExcludedCountries);
    }

    @GET
    @Timed
    @Path("/customfields/{networkParticipantId}")
    public ParticipantCustomFields getParticipantCustomFields(@PathParam("networkParticipantId") @Valid @Positive int networkParticipantId) {
        return rulesService.getParticipantCustomFields(networkParticipantId);
    }

    @POST
    @Timed
    @Path("/customfields/refresh")
    @RolesAllowed({"NETWORK_ADMIN", "COMPANY_USER_ADMIN"})
    public ParticipantCustomFields refreshParticipantCustomFields(@Context SecurityContext context, @Valid @NotNull ParticipantCustomFields participantCustomFields) {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) context.getUserPrincipal();
        return rulesService.refreshParticipantCustomFields(inttraPrincipal, participantCustomFields);
    }
}

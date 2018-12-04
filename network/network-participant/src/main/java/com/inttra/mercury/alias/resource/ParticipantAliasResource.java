package com.inttra.mercury.alias.resource;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.alias.model.Alias;
import com.inttra.mercury.alias.model.OwnerEntityType;
import com.inttra.mercury.alias.service.ParticipantAliasService;

import javax.annotation.security.RolesAllowed;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import javax.ws.rs.Consumes;
import javax.ws.rs.DELETE;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.PUT;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.Optional;

@Singleton
@Path("/participants")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ParticipantAliasResource {

    private ParticipantAliasService aliasService;

    @Inject
    public ParticipantAliasResource(ParticipantAliasService aliasService) {
        this.aliasService = aliasService;
    }

    /**
     * TODO: deprecate
     */
    @GET
    @Timed
    @Path("/{participantId}/aliases")
    public Optional<Alias> findAlias(@PathParam("participantId") Integer refParticipantId,
                                     @NotNull @QueryParam("ownerId") Integer ownerId) {
        return aliasService.getAlias(OwnerEntityType.PARTICIPANT, ownerId, refParticipantId);
    }

    @GET
    @Timed
    @Path("/aliases")
    public Optional<Alias> findAliasById(@NotNull @QueryParam("participantId") Integer refParticipantId,
                                         @NotNull @QueryParam("ownerId") Integer ownerId) {
        return aliasService.getAlias(OwnerEntityType.PARTICIPANT, ownerId, refParticipantId);
    }

    @GET
    @Timed
    @Path("/aliases/{alias}")
    public Optional<Alias> findAlias(@NotNull @PathParam("alias") String alias,
                                     @NotNull @QueryParam("participantId") Integer ownerId) {
        return aliasService.getAlias(OwnerEntityType.PARTICIPANT, ownerId, alias);
    }

    @POST
    @Timed
    public Alias addAlias(@Valid Alias newAlias) {
        Optional<Alias> alias = aliasService.create(newAlias);
        return alias.orElseThrow(() -> new WebApplicationException(Response.Status.INTERNAL_SERVER_ERROR));
    }

    @PUT
    @Timed
    @Path("/aliases/{id}")
    public Alias updateAlias(@Valid Alias changedAlias, @PathParam("id") int aliasId) {
        changedAlias.setId(aliasId);
        Optional<Alias> alias = aliasService.update(changedAlias);
        return alias.orElseThrow(() -> new WebApplicationException(Response.Status.INTERNAL_SERVER_ERROR));
    }

    @DELETE
    @Timed
    @Path("/aliases/{id}")
    public void updateAlias(@PathParam("id") int aliasId) {
        aliasService.delete(aliasId);
    }

}

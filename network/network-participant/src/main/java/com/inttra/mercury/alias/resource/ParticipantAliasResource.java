package com.inttra.mercury.alias.resource;

import com.codahale.metrics.annotation.Timed;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.alias.model.Alias;
import com.inttra.mercury.alias.service.ParticipantAliasMercuryService;
import com.inttra.mercury.alias.service.ParticipantAliasService;
import com.inttra.mercury.auth.model.InttraPrincipal;
import lombok.extern.slf4j.Slf4j;

import jakarta.annotation.security.RolesAllowed;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import java.util.List;
import java.util.Optional;

@Singleton
@Path("/participants")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Slf4j
public class ParticipantAliasResource {

    public static final int INTTRA_COMPANY_ID = 1000;
    public static final String SHARED_ALIAS_DELETE_MSG = "Participant Alias selected for deletion is a shared alias, which can not be deleted";
    public static final String ALIAS_EMPTY_MSG = "Participant Alias value cannot be empty";

    private final ParticipantAliasService aliasService;

    @Inject
    public ParticipantAliasResource(ParticipantAliasService aliasService, ParticipantAliasMercuryService participantAliasMercuryService) {
        this.aliasService = aliasService;
    }

    @GET
    @Timed
    @Path("/{participantId}/aliases")
    public Optional<Alias> findAlias(@PathParam("participantId") Integer refParticipantId,
                                     @NotNull @QueryParam("ownerId") Integer ownerId,
                                     @QueryParam("primeOnly") boolean primeOnly) {
        return aliasService.getParticipantAlias(ownerId, refParticipantId,primeOnly);
    }

    @GET
    @Timed
    @Path("/aliases/{alias}")
    public Optional<List<Alias>> findAlias(@NotNull @PathParam("alias") String alias,
                                           @NotNull @QueryParam("participantId") Integer ownerId) {
        List<Alias> aliasList = aliasService.getParticipantAlias(ownerId, alias);
        return aliasList.isEmpty() ? Optional.empty() : Optional.of(aliasList);
    }

    @GET
    @Timed
    @Path("/aliases/{ownerNetworkparticipantId}/{alias}")
    public List<Alias> searchAlias(@NotNull @Positive @PathParam("ownerNetworkparticipantId") Integer ownerId,
                                   @NotEmpty @PathParam("alias") String alias,
                                   @QueryParam("shared") boolean shared) {
        return aliasService.searchAliasByOwner(ownerId, alias, shared);
    }

    @GET
    @Timed
    @Path("/aliases")
    @RolesAllowed({"NETWORK_ADMIN", "COMPANY_USER_ADMIN"})
    public List<Alias> findParticipantsAlias(@Context SecurityContext context, @NotNull @QueryParam("ownerId") Integer ownerId) {
        InttraPrincipal loggedInUser = (InttraPrincipal) context.getUserPrincipal();
        verifyUserCompany(loggedInUser, ownerId);

        return aliasService.getParticipantAliasByOwner(ownerId);
    }

    @POST
    @Timed
    @RolesAllowed({"NETWORK_ADMIN", "COMPANY_USER_ADMIN"})
    public Alias addAlias(@Context SecurityContext context, @Valid Alias newAlias) {
        if(Strings.isNullOrEmpty(newAlias.getAlias().trim())) {
            throw new WebApplicationException(ALIAS_EMPTY_MSG, Response.Status.BAD_REQUEST);
        } else {
            InttraPrincipal actor = (InttraPrincipal) context.getUserPrincipal();
            verifyUserCompany(actor, newAlias.getOwnerId());
            Optional<Alias> alias = aliasService.create(newAlias, actor);
            return alias.orElseThrow(() -> new WebApplicationException(Response.Status.INTERNAL_SERVER_ERROR));
        }
    }

    @PUT
    @Timed
    @Path("/aliases/{id}")
    @RolesAllowed({"NETWORK_ADMIN", "COMPANY_USER_ADMIN"})
    public Alias updateAlias(@Context SecurityContext context, @Valid Alias changedAlias, @PathParam("id") int aliasId) {
        if (Strings.isNullOrEmpty(changedAlias.getAlias().trim())) {
            throw new WebApplicationException(ALIAS_EMPTY_MSG, Response.Status.BAD_REQUEST);
        } else {
            InttraPrincipal actor = (InttraPrincipal) context.getUserPrincipal();
            verifyUserCompany(actor, changedAlias.getOwnerId());
            Optional<Alias> alias = aliasService.update(aliasId, changedAlias, actor);
            return alias.orElseThrow(
                    () -> new WebApplicationException(Response.Status.INTERNAL_SERVER_ERROR));
        }
    }

    @DELETE
    @Timed
    @Path("/aliases/{id}")
    @RolesAllowed({"NETWORK_ADMIN", "COMPANY_USER_ADMIN"})
    public void deleteAlias(@Context SecurityContext context, @PathParam("id") int aliasId) {

        InttraPrincipal actor = (InttraPrincipal) context.getUserPrincipal();
        Alias alias = aliasService.getAliasById(aliasId);

        if (alias != null) {
            if (actor.getCompanyId() == INTTRA_COMPANY_ID){
                aliasService.delete(alias, actor);
            }
            else if(alias.isDefaultCompany()) {
                throw new WebApplicationException(SHARED_ALIAS_DELETE_MSG, Response.Status.BAD_REQUEST);
            }
            else {
                verifyUserCompany(actor, alias.getOwnerId());
                aliasService.delete(alias, actor);
            }
        }
        else {
            throw new WebApplicationException(Response.Status.NOT_FOUND);
        }
    }


    private void verifyUserCompany(InttraPrincipal loggedInUser, int ownerId) {
        if ((!loggedInUser.getCompanyId().equals(INTTRA_COMPANY_ID)) && (!loggedInUser.getNetworkParticipantId().equals(ownerId))) {
            throw new WebApplicationException(Response.Status.FORBIDDEN);
        }
    }

}

package com.inttra.mercury.alias.resource;

import com.codahale.metrics.annotation.Timed;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.alias.model.Alias;
import com.inttra.mercury.alias.model.OwnerEntityType;
import com.inttra.mercury.alias.service.ParticipantAliasService;
import com.inttra.mercury.alias.service.ParticipantAliasMercuryService;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import lombok.extern.slf4j.Slf4j;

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
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.SecurityContext;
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
    private final ParticipantAliasMercuryService participantAliasMercuryService;

    @Inject
    public ParticipantAliasResource(ParticipantAliasService aliasService, ParticipantAliasMercuryService participantAliasMercuryService) {
        this.aliasService = aliasService;
        this.participantAliasMercuryService = participantAliasMercuryService;
    }

    @GET
    @Timed
    @Path("/{participantId}/aliases")
    public Optional<Alias> findAlias(@PathParam("participantId") Integer refParticipantId,
                                     @NotNull @QueryParam("ownerId") Integer ownerId) {
        return participantAliasMercuryService.getAlias(OwnerEntityType.PARTICIPANT, ownerId, refParticipantId);
    }

    @GET
    @Timed
    @Path("/aliases/{alias}")
    public Optional<List<Alias>> findAlias(@NotNull @PathParam("alias") String alias,
                                           @NotNull @QueryParam("participantId") Integer ownerId) {
        List<Alias> aliasList = participantAliasMercuryService.getAlias(OwnerEntityType.PARTICIPANT, ownerId, alias);
        return aliasList.isEmpty() ? Optional.empty() : Optional.of(aliasList);
    }

    @GET
    @Timed
    @Path("/aliases")
    @RolesAllowed({"NETWORK_ADMIN", "COMPANY_USER_ADMIN"})
    public List<Alias> findParticipantsAlias(@Context SecurityContext context, @NotNull @QueryParam("ownerId") Integer ownerId) {
        InttraPrincipal loggedInUser = (InttraPrincipal) context.getUserPrincipal();
        verifyUserCompany(loggedInUser, ownerId);

        return participantAliasMercuryService.getAlias(ownerId);
    }

    @POST
    @Timed
    @RolesAllowed({"NETWORK_ADMIN", "COMPANY_USER_ADMIN"})
    public Alias addAlias(@Context SecurityContext context, @Valid Alias newAlias) {
        if(Strings.isNullOrEmpty(newAlias.getAlias().trim())) {
            throw new WebApplicationException(ALIAS_EMPTY_MSG, Response.Status.BAD_REQUEST);
        } else {
            InttraPrincipal actor = (InttraPrincipal) context.getUserPrincipal();
            User user = (User)context.getUserPrincipal();
            verifyUserCompany(actor, newAlias.getOwnerId());

            Optional<Alias> alias = aliasService.create(newAlias, actor, user);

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
            User user = (User)context.getUserPrincipal();
            verifyUserCompany(actor, changedAlias.getOwnerId());

            Optional<Alias> alias = aliasService.update(aliasId, changedAlias, actor, user);

            return alias.orElseThrow(
                    () -> new WebApplicationException(Response.Status.INTERNAL_SERVER_ERROR));
        }
    }

    @DELETE
    @Timed
    @Path("/aliases/{id}")
    @RolesAllowed({"NETWORK_ADMIN", "COMPANY_USER_ADMIN"})
    public void deleteAlias(@Context SecurityContext context, @PathParam("id") int aliasId) {
        Alias alias = findAliasById(aliasId);
        InttraPrincipal actor = (InttraPrincipal) context.getUserPrincipal();
        User user = (User)context.getUserPrincipal();

        if (alias != null) {
            if(alias.isDefaultCompany()) {
                throw new WebApplicationException(SHARED_ALIAS_DELETE_MSG, Response.Status.BAD_REQUEST);
            } else {
                verifyUserCompany(actor, alias.getOwnerId());
                aliasService.delete(aliasId, user);
            }
        }
    }


    public Alias findAliasById(int aliasId) {
        Optional<Alias> alias = participantAliasMercuryService.getAliasById(aliasId);
        return alias.orElseThrow(() -> new WebApplicationException(Response.Status.NOT_FOUND));
    }


    private void verifyUserCompany(InttraPrincipal loggedInUser, int ownerId) {
        if ((!loggedInUser.getCompanyId().equals(INTTRA_COMPANY_ID)) && (!loggedInUser.getNetworkParticipantId().equals(ownerId))) {
            throw new WebApplicationException(Response.Status.FORBIDDEN);
        }
    }

}

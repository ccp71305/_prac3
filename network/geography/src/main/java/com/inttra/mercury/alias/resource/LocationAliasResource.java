package com.inttra.mercury.alias.resource;

import com.codahale.metrics.annotation.Timed;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.alias.model.LocationAlias;
import com.inttra.mercury.alias.model.OwnerEntityType;
import com.inttra.mercury.alias.service.LocationAliasService;
import com.inttra.mercury.alias.service.LocationAliasMercuryService;
import com.inttra.mercury.auth.model.InttraPrincipal;
import lombok.extern.slf4j.Slf4j;

import jakarta.annotation.security.RolesAllowed;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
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
@Path("/geography")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Slf4j
public class LocationAliasResource {

    public static final int INTTRA_COMPANY_ID = 1000;
    public static final String SHARED_ALIAS_DELETE_MSG = "Location Alias selected for deletion is a shared alias, which can not be deleted";
    public static final String ALIAS_EMPTY_MSG = "Location Alias value cannot be empty";

    private final LocationAliasService aliasService;
    private final LocationAliasMercuryService locationAliasMercuryService;

    @Inject
    public LocationAliasResource(LocationAliasService aliasService, LocationAliasMercuryService locationAliasMercuryService) {
        this.aliasService = aliasService;
        this.locationAliasMercuryService = locationAliasMercuryService;
    }

    @GET
    @Path("/{locationId}/aliases")
    @RolesAllowed({"NETWORK_USER", "NETWORK_ADMIN"})
    @Timed
    public LocationAlias findAlias(@PathParam("locationId") Integer locationId,
                                   @NotNull @QueryParam("ownerId") Integer ownerId,
                                   @QueryParam("primeOnly") boolean primeOnly) {
        Optional<LocationAlias> resolvedAlias = locationAliasMercuryService.getAlias(OwnerEntityType.PARTICIPANT, ownerId, locationId,primeOnly);
        return resolvedAlias.orElseThrow(() -> new WebApplicationException(Response.Status.NOT_FOUND));
    }

    @GET
    @Path("/aliases/{alias}")
    @RolesAllowed({"NETWORK_USER", "NETWORK_ADMIN"})
    @Timed
    public LocationAlias findAlias(@NotNull @PathParam("alias") String alias,
                                   @QueryParam("participantId") Integer ownerId) {
        Optional<LocationAlias> resolvedAlias = locationAliasMercuryService.getAlias(OwnerEntityType.PARTICIPANT, ownerId, alias);
        return resolvedAlias.orElseThrow(() -> new WebApplicationException(Response.Status.NOT_FOUND));
    }

    @GET
    @Path("/aliases")
    @RolesAllowed({"NETWORK_ADMIN", "COMPANY_USER_ADMIN"})
    @Timed
    public List<LocationAlias> findLocationsAlias(@Context SecurityContext context,
                                                  @NotNull @QueryParam("ownerId") Integer ownerId) {
        InttraPrincipal loggedInUser = (InttraPrincipal) context.getUserPrincipal();
        verifyUserCompany(loggedInUser, ownerId);

        return locationAliasMercuryService.getAlias(ownerId);
    }

    @POST
    @RolesAllowed({"NETWORK_ADMIN", "COMPANY_USER_ADMIN"})
    @Timed
    public LocationAlias addAlias(@Context SecurityContext context, @Valid LocationAlias newAlias) {
        if (Strings.isNullOrEmpty(newAlias.getAlias().trim())) {
            throw new WebApplicationException(ALIAS_EMPTY_MSG, Response.Status.BAD_REQUEST);
        } else {
            InttraPrincipal loggedInUser = (InttraPrincipal) context.getUserPrincipal();
            verifyUserCompany(loggedInUser, newAlias.getOwnerId());

            Optional<LocationAlias> alias = aliasService.create(newAlias, loggedInUser);

            return alias.orElseThrow(() -> new WebApplicationException(Response.Status.INTERNAL_SERVER_ERROR));
        }
    }

    @PUT
    @Path("/aliases/{id}")
    @RolesAllowed({"NETWORK_ADMIN", "COMPANY_USER_ADMIN"})
    @Timed
    public LocationAlias updateAlias(@Context SecurityContext context, @Valid LocationAlias changedAlias, @PathParam("id") int aliasId) {
        if (Strings.isNullOrEmpty(changedAlias.getAlias().trim())) {
            throw new WebApplicationException(ALIAS_EMPTY_MSG, Response.Status.BAD_REQUEST);
        } else {
            InttraPrincipal loggedInUser = (InttraPrincipal) context.getUserPrincipal();
            verifyUserCompany(loggedInUser, changedAlias.getOwnerId());

            Optional<LocationAlias> alias = aliasService.update(aliasId, changedAlias, loggedInUser);
            return alias.orElseThrow(
                    () -> new WebApplicationException(Response.Status.INTERNAL_SERVER_ERROR));
        }
    }

    @DELETE
    @Path("/aliases/{id}")
    @RolesAllowed({"NETWORK_ADMIN", "COMPANY_USER_ADMIN"})
    @Timed
    public void deleteAlias(@Context SecurityContext context, @PathParam("id") int aliasId) {
        LocationAlias locationAlias = findAliasById(aliasId);
        InttraPrincipal actor = (InttraPrincipal) context.getUserPrincipal();

        if (locationAlias != null) {
            if (actor.getCompanyId() == INTTRA_COMPANY_ID) {
                aliasService.delete(locationAlias, actor);
            }
            else if (locationAlias.isDefaultLocation()) {
                throw new WebApplicationException(SHARED_ALIAS_DELETE_MSG, Response.Status.BAD_REQUEST);
            }
            else {
                verifyUserCompany(actor, locationAlias.getOwnerId());
                aliasService.delete(locationAlias, actor);
            }
        }
        else {
            throw new WebApplicationException(Response.Status.NOT_FOUND);
        }
    }

    public LocationAlias findAliasById(int aliasId) {
        Optional<LocationAlias> alias = locationAliasMercuryService.getAliasById(aliasId);
        return alias.orElseThrow(() -> new WebApplicationException(Response.Status.NOT_FOUND));
    }

    private void verifyUserCompany(InttraPrincipal loggedInUser, int ownerId) {
        if ((!loggedInUser.getCompanyId().equals(INTTRA_COMPANY_ID)) && (!loggedInUser.getNetworkParticipantId().equals(ownerId))) {
            throw new WebApplicationException(Response.Status.FORBIDDEN);
        }
    }

}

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
                                   @NotNull @QueryParam("ownerId") Integer ownerId) {
        Optional<LocationAlias> resolvedAlias = locationAliasMercuryService.getAlias(OwnerEntityType.PARTICIPANT, ownerId, locationId);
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
            User user = (User)context.getUserPrincipal();
            verifyUserCompany(loggedInUser, newAlias.getOwnerId());

            Optional<LocationAlias> alias = aliasService.create(newAlias, loggedInUser, user);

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
            User user = (User)context.getUserPrincipal();
            verifyUserCompany(loggedInUser, changedAlias.getOwnerId());

            Optional<LocationAlias> alias = aliasService.update(aliasId, changedAlias, loggedInUser, user);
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
        User user = (User)context.getUserPrincipal();

        if (locationAlias != null) {
            if(locationAlias.isDefaultLocation()) {
                throw new WebApplicationException(SHARED_ALIAS_DELETE_MSG, Response.Status.BAD_REQUEST);
            } else {
                verifyUserCompany(actor, locationAlias.getOwnerId());
                aliasService.delete(aliasId, user);
            }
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

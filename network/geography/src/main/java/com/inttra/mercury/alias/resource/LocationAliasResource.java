package com.inttra.mercury.alias.resource;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.alias.model.LocationAlias;
import com.inttra.mercury.alias.model.OwnerEntityType;
import com.inttra.mercury.alias.service.LocationAliasService;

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
import java.util.List;
import java.util.Optional;

@Singleton
@Path("/geography")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class LocationAliasResource {

    private LocationAliasService aliasService;

    @Inject
    public LocationAliasResource(LocationAliasService aliasService) {
        this.aliasService = aliasService;
    }

    @GET
    @Path("/{locationId}/aliases")
    @RolesAllowed({"NETWORK_USER", "NETWORK_ADMIN"})
    @Timed
    public LocationAlias findAlias(@PathParam("locationId") Integer locationId,
                           @NotNull @QueryParam("ownerId") Integer ownerId) {
        Optional<LocationAlias> resolvedAlias = aliasService.getAlias(OwnerEntityType.PARTICIPANT, ownerId, locationId);
        return resolvedAlias.orElseThrow(() -> new WebApplicationException(Response.Status.NOT_FOUND));
    }

    @GET
    @Path("/aliases/{alias}")
    @RolesAllowed({"NETWORK_USER", "NETWORK_ADMIN"})
    @Timed
    public LocationAlias findAlias(@NotNull @PathParam("alias") String alias,
                           @QueryParam("participantId") Integer ownerId) {
        Optional<LocationAlias> resolvedAlias = aliasService.getAlias(OwnerEntityType.PARTICIPANT, ownerId, alias);
        return resolvedAlias.orElseThrow(() -> new WebApplicationException(Response.Status.NOT_FOUND));
    }

    @GET
    @Path("/aliases")
    @RolesAllowed({"NETWORK_USER", "NETWORK_ADMIN"})
    @Timed
    public Optional<List<LocationAlias>> findLocationsAlias(@NotNull @QueryParam("ownerId") Integer ownerId) {
        List<LocationAlias> locationAliasList = aliasService.getAlias(ownerId);
        return locationAliasList.isEmpty() ? Optional.empty() : Optional.ofNullable(locationAliasList);
    }

    @POST
    @RolesAllowed({"NETWORK_USER", "NETWORK_ADMIN"})
    @Timed
    public LocationAlias addAlias(@Valid LocationAlias newAlias) {
        Optional<LocationAlias> alias = aliasService.create(newAlias);
        return alias.orElseThrow(() -> new WebApplicationException(Response.Status.INTERNAL_SERVER_ERROR));
    }

    @PUT
    @Path("/aliases/{id}")
    @RolesAllowed({"NETWORK_USER", "NETWORK_ADMIN"})
    @Timed
    public LocationAlias updateAlias(@Valid LocationAlias changedAlias, @PathParam("id") int aliasId) {
        changedAlias.setId(aliasId);
        Optional<LocationAlias> alias = aliasService.update(changedAlias);
        return alias.orElseThrow(() -> new WebApplicationException(Response.Status.INTERNAL_SERVER_ERROR));
    }

    @DELETE
    @Path("/aliases/{id}")
    @RolesAllowed({"NETWORK_USER", "NETWORK_ADMIN"})
    @Timed
    public void updateAlias(@PathParam("id") int aliasId) {
        aliasService.delete(aliasId);
    }
}

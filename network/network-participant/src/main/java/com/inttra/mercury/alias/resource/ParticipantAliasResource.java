package com.inttra.mercury.alias.resource;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.alias.model.Alias;
import com.inttra.mercury.alias.model.OwnerEntityType;
import com.inttra.mercury.alias.model.ReferencedEntityType;
import com.inttra.mercury.alias.service.ParticipantAliasService;
import org.apache.commons.lang3.StringUtils;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import javax.ws.rs.BadRequestException;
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
@Path("/reference/participants/aliases")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ParticipantAliasResource {

    private ParticipantAliasService aliasService;

    @Inject
    public ParticipantAliasResource(ParticipantAliasService aliasService) {
        this.aliasService = aliasService;
    }

    @GET
    @Path("/{ownerType}/{ownerId}/{refType}")
    @Timed
    public Alias findAlias(@PathParam("ownerType") OwnerEntityType ownerType,
                           @NotNull @PathParam("ownerId") Integer ownerId,
                           @PathParam("refType") ReferencedEntityType refType,
                           @QueryParam("alias") String alias,
                           @QueryParam("refId") Integer refId) {
        Optional<Alias> resolvedAlias;
        if (StringUtils.isNotBlank(alias)) {
            resolvedAlias = aliasService.getAlias(ownerType, ownerId, alias, refType);
        } else if (refId != null) {
            resolvedAlias = aliasService.getAlias(ownerType, ownerId, refType, refId);
        } else {
            throw new BadRequestException("Whether 'alias' or 'refId' query param is required");
        }
        return resolvedAlias.orElseThrow(() -> new WebApplicationException(Response.Status.NOT_FOUND));
    }

    @POST
    @Timed
    public Alias addAlias(@Valid Alias newAlias) {
        Optional<Alias> alias = aliasService.create(newAlias);
        return alias.orElseThrow(() -> new WebApplicationException(Response.Status.INTERNAL_SERVER_ERROR));
    }

    @PUT
    @Path("/{id}")
    @Timed
    public Alias updateAlias(@Valid Alias changedAlias, @PathParam("id") int aliasId) {
        changedAlias.setId(aliasId);
        Optional<Alias> alias = aliasService.update(changedAlias);
        return alias.orElseThrow(() -> new WebApplicationException(Response.Status.INTERNAL_SERVER_ERROR));
    }

    @DELETE
    @Path("/{id}")
    @Timed
    public void updateAlias(@PathParam("id") int aliasId) {
        aliasService.delete(aliasId);
    }
}

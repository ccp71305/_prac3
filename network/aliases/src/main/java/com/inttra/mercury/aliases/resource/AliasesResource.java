package com.inttra.mercury.aliases.resource;

import com.codahale.metrics.annotation.Timed;
import com.inttra.mercury.aliases.model.Alias;
import com.inttra.mercury.aliases.model.OwnerEntityType;
import com.inttra.mercury.aliases.model.ReferencedEntityType;
import com.inttra.mercury.aliases.service.AliasesService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import javax.inject.Inject;
import javax.inject.Singleton;
import javax.validation.Valid;
import javax.validation.constraints.Min;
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
@Path("/alias")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Slf4j
@Deprecated
public class AliasesResource {
    private final AliasesService aliasesService;

    @Inject
    public AliasesResource(AliasesService aliasesService) {
        this.aliasesService = aliasesService;
    }

    /**
     * If "alias" query parameter not blank then read it as:
     * Which exactly {refType} is called {alias} by {owner} with {id}?
     * E.g. Which exactly Location is called "Jurong" by Participant #1?
     * <p>
     * If "refId" parameter is greater then zero then read it as:
     * What is primary alias between owner entity and referenced entity?
     * E.g. How does Participant #1 primarily call Location #3?
     *
     * @param refType   - type of referenced entity (Location, Participant, etc.)
     * @param refId     - id of referenced entity
     * @param alias     - owner-specific name for exact referenced entity
     * @param ownerType - type of owner entity (Participant, Partnership, etc.)
     * @param ownerId   - id of owner entity
     * @return referenced entity id with full alias info.
     * @throws 404 if no result found, 400 if params are invalid
     */
    @GET
    @Path("/{owner}/{ownerId}/{refType}")
    @Timed
    public Alias findReferencedEntity(@PathParam("owner") OwnerEntityType ownerType,
                                      @Min(1)
                                      @PathParam("ownerId") int ownerId,
                                      @PathParam("refType") ReferencedEntityType refType,
                                      @QueryParam("alias") String alias,
                                      @QueryParam("refId") int refId) {
        Optional<Alias> resolvedAlias;
        if (StringUtils.isNotBlank(alias)) {
            resolvedAlias = aliasesService.getAlias(ownerType, ownerId, alias, refType);
        } else if (refId > 0) {
            resolvedAlias = aliasesService.getPrimaryAlias(ownerType, ownerId, refType, refId);
        } else {
            throw new BadRequestException("Whether alias or refId query param is required");
        }
        return resolvedAlias.orElseThrow(() -> new WebApplicationException(Response.Status.NOT_FOUND));
    }

    @POST
    @Timed
    public Alias addAlias(@Valid Alias newAlias) {
        Optional<Alias> alias = aliasesService.create(newAlias);
        return alias.orElseThrow(() ->  new WebApplicationException(Response.Status.INTERNAL_SERVER_ERROR));
    }

    @PUT
    @Path("/{id}")
    @Timed
    public Alias updateAlias(@Valid Alias changedAlias, @PathParam("id") int aliasId) {
        changedAlias.setId(aliasId);
        Optional<Alias> alias = aliasesService.update(changedAlias);
        return alias.orElseThrow(() ->  new WebApplicationException(Response.Status.INTERNAL_SERVER_ERROR));
    }

    @DELETE
    @Path("/{id}")
    @Timed
    public void updateAlias(@PathParam("id") int aliasId) {
        aliasesService.delete(aliasId);
    }
}

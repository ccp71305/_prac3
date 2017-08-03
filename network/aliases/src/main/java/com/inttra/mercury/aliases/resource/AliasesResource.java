package com.inttra.mercury.aliases.resource;

import com.codahale.metrics.annotation.Timed;
import com.inttra.mercury.aliases.model.Alias;
import com.inttra.mercury.aliases.model.OwnerEntityType;
import com.inttra.mercury.aliases.model.ReferencedEntityType;
import com.inttra.mercury.aliases.persistence.AliasesDao;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import javax.inject.Singleton;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

@Singleton
@Path("/alias")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Slf4j
public class AliasesResource {
    private final AliasesDao aliasesDao;

    @Inject
    public AliasesResource(AliasesDao aliasesDao) {
        this.aliasesDao = aliasesDao;
    }

    /**
     * Read it as:
     * Which exactly {refType} is called {alias} by {owner} with {id}?
     * E.g. Which exactly Location is called "Jurong" by Participant #1?
     *
     * @param refType   - type of referenced entity (Location, Participant, etc.)
     * @param alias     - owner-specific name for exact referenced entity
     * @param ownerType - type of owner entity (Participant, Partnership, etc.)
     * @param ownerId   - id of owner entity
     * @return referenced entity id with full alias info.
     * @throws 404 if no result found, 400 if params are invalid
     */
    @GET
    @Path("/key/{refType}/{alias}")
    @Timed
    public Alias findReferencedEntity(@PathParam("refType") ReferencedEntityType refType,
                                      @PathParam("alias") String alias,
                                      @NotNull
                                      @QueryParam("owner") OwnerEntityType ownerType,
                                      @Min(1)
                                      @QueryParam("id") int ownerId) {
        final Alias aliasByOwner = aliasesDao.getAlias(ownerType, ownerId, alias, refType);
        if (aliasByOwner == null) {
            throw new WebApplicationException(Response.Status.NOT_FOUND);
        }
        return aliasByOwner;
    }

    /**
     * Read it as:
     * What is primary alias between owner entity and referenced entity?
     * E.g. How does Participant #1 primarily call Location #3?
     *
     * @param refType - type of referenced entity (Location, Participant, etc.)
     * @param refId - id of referenced entity
     * @param ownerType - type of owner entity (Participant, Partnership, etc.)
     * @param ownerId - id of owner entity
     * @return primary alias info (if there is no primary returns first found)
     * @throws 404 if no result found, 400 if params are invalid
     */
    @GET
    @Path("/value/{refType}/{refId}")
    @Timed
    public Alias findAliasesBetweenEntities(@PathParam("refType") ReferencedEntityType refType,
                                            @PathParam("refId") int refId,
                                            @NotNull
                                            @QueryParam("owner") OwnerEntityType ownerType,
                                            @Min(1)
                                            @QueryParam("id") int ownerId) {
        final Alias primaryAlias = aliasesDao.getPrimaryAlias(ownerType, ownerId, refType, refId);
        if (primaryAlias == null) {
            throw new WebApplicationException(Response.Status.NOT_FOUND);
        }
        return primaryAlias;
    }
}

package com.inttra.mercury.aliases.resource;

import com.codahale.metrics.annotation.Timed;
import com.inttra.mercury.aliases.model.Alias;
import com.inttra.mercury.aliases.model.OwnerEntityType;
import com.inttra.mercury.aliases.model.ReferencedEntityType;
import com.inttra.mercury.aliases.persistence.AliasesDao;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import javax.inject.Singleton;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.List;

@Singleton
@Path("/aliases")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Slf4j
public class AliasesResource {
    private final AliasesDao aliasesDao;

    @Inject
    public AliasesResource(AliasesDao aliasesDao) {
        this.aliasesDao = aliasesDao;
    }

    @GET
    @Path("/{ownerType}/{ownerId}/{alias}")
    @Timed
    public Alias findReferencedEntity(@PathParam("ownerType") OwnerEntityType ownerType,
                                      @PathParam("ownerId") int ownerId,
                                      @PathParam("alias") String alias) {
        Alias aliasByOwner = aliasesDao.getAlias(ownerType, ownerId, alias);
        if (aliasByOwner == null) {
            throw new WebApplicationException(Response.Status.NOT_FOUND);
        }
        return aliasByOwner;
    }

    @GET
    @Path("/search")
    @Timed
    public List<Alias> findAliasesBetweenOwnerAndRef(@QueryParam("ownerType") OwnerEntityType ownerType,
                                                     @QueryParam("ownerId") int ownerId,
                                                     @QueryParam("refType") ReferencedEntityType refType,
                                                     @QueryParam("refId") int refId) {
        return aliasesDao.queryAliases(ownerType, ownerId, refType, refId);
    }
}

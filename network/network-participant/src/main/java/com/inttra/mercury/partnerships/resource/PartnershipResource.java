package com.inttra.mercury.partnerships.resource;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.partnerships.model.Partnership;
import com.inttra.mercury.partnerships.persistence.PartnershipDao;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Singleton;
import javax.ws.rs.*;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.SecurityContext;
import java.util.List;

@Singleton
@Path("/partnerships")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Slf4j
public class PartnershipResource {

    private final PartnershipDao partnershipDao;

    @Inject
    public PartnershipResource(PartnershipDao partnershipDao) {
        this.partnershipDao = partnershipDao;
    }

    @GET
    @Timed
    public List<Partnership> getPartnerships(@Context SecurityContext securityContext) {
        final InttraPrincipal principal = (InttraPrincipal) securityContext.getUserPrincipal();
        List<Partnership> partnerships = partnershipDao.getPartnerships(principal.getNetworkParticipantId());

        if (partnerships == null || partnerships.size() ==0) {
            throw new WebApplicationException(Response.Status.NOT_FOUND);
        }

        return partnerships;
    }

}

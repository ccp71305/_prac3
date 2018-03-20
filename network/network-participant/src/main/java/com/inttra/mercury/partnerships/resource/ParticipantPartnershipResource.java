package com.inttra.mercury.partnerships.resource;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.partnerships.model.ParticipantPartnership;
import com.inttra.mercury.partnerships.persistence.ParticipantPartnershipDao;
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
public class ParticipantPartnershipResource {

    private final ParticipantPartnershipDao participantPartnershipDao;

    @Inject
    public ParticipantPartnershipResource(ParticipantPartnershipDao participantPartnershipDao) {
        this.participantPartnershipDao = participantPartnershipDao;
    }

    @GET
    @Timed
    public List<ParticipantPartnership> getPartnerships(@Context SecurityContext securityContext) {
        final InttraPrincipal principal = (InttraPrincipal) securityContext.getUserPrincipal();
        List<ParticipantPartnership> participantPartnerships = participantPartnershipDao.getPartnerships(principal.getNetworkParticipantId());

        if (participantPartnerships == null || participantPartnerships.size() ==0) {
            throw new WebApplicationException(Response.Status.NOT_FOUND);
        }

        return participantPartnerships;
    }

}

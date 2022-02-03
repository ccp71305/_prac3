package com.inttra.mercury.partnerships.resource;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantService;
import com.inttra.mercury.partnerships.model.Partnership;
import com.inttra.mercury.partnerships.persistence.PartnershipDao;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.exceptions.PersistenceException;

import javax.annotation.security.RolesAllowed;
import javax.inject.Singleton;
import javax.ws.rs.*;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.SecurityContext;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Singleton
@Path("/partnerships")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Slf4j
public class PartnershipResource {

    private final PartnershipDao partnershipDao;
    private final NetworkParticipantService networkParticipantService;

    @Inject
    public PartnershipResource(PartnershipDao partnershipDao, NetworkParticipantService networkParticipantService) {
        this.partnershipDao = partnershipDao;
        this.networkParticipantService = networkParticipantService;
    }

    @GET
    @Timed
    public List<NetworkParticipant> getPartnerships(@Context SecurityContext securityContext) {
        final InttraPrincipal principal = (InttraPrincipal) securityContext.getUserPrincipal();
        List<Partnership> partnerships = partnershipDao.getPartnerships(principal.getNetworkParticipantId());

        if (partnerships == null || partnerships.size()==0) {
            throw new WebApplicationException(Response.Status.NOT_FOUND);
        }

        List<Integer> partnershipParticipants = partnerships.stream().map(Partnership::getTargetNetworkParticipantId).collect(Collectors.toList());
        return networkParticipantService.getNetworkParticipants(partnershipParticipants);
    }

    @GET
    @Timed
    @Path("/{sourceParticipantId}")
    @RolesAllowed({"NETWORK_ADMIN"})
    public List<Partnership> getPartnerships(@PathParam("sourceParticipantId") Integer sourceParticipantId) {
        List<Partnership> partnerships = partnershipDao.getPartnerships(sourceParticipantId);

        if (partnerships == null || partnerships.size()==0) {
            throw new WebApplicationException(Response.Status.NOT_FOUND);
        }

        return partnerships;
    }
    
    @GET
    @Timed
    @Path("/verify/{sourceParticipantId}")
    public List<NetworkParticipant> getPartnershipParticipants(@PathParam("sourceParticipantId") Integer sourceParticipantId) {
        List<Partnership> partnerships = partnershipDao.getPartnerships(sourceParticipantId);
        if (partnerships == null || partnerships.size()==0) {
            throw new WebApplicationException(Response.Status.NOT_FOUND);
        }
        List<Integer> partnershipParticipants = partnerships.stream().map(Partnership::getTargetNetworkParticipantId).collect(Collectors.toList());
        return networkParticipantService.getNetworkParticipants(partnershipParticipants);        
    }

    @POST
    @Timed
    @RolesAllowed({"NETWORK_ADMIN"})
    public void addParticipantPartnerships(List<Partnership> partnerships) {
        try {
            partnershipDao.addParticipantPartnerships(partnerships);
        } catch (PersistenceException pe) {
            throw new WebApplicationException(pe.getMessage(), Response.Status.BAD_REQUEST);
        }
    }

    @DELETE
    @Timed
    @RolesAllowed({"NETWORK_ADMIN"})
    public void deleteParticipantPartnership(Partnership partnership) {
        if (partnership == null ||
                partnership.getSourceNetworkParticipantId() == null || partnership.getSourceNetworkParticipantId().equals(0) ||
                partnership.getTargetNetworkParticipantId() == null || partnership.getTargetNetworkParticipantId().equals(0)) {
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        }
        partnershipDao.deleteParticipantPartnerships(partnership);
    }

}

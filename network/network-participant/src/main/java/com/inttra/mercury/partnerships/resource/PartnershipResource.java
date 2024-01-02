package com.inttra.mercury.partnerships.resource;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantService;
import com.inttra.mercury.partnerships.model.Partnership;
import com.inttra.mercury.partnerships.model.PartnershipView;
import com.inttra.mercury.partnerships.persistence.PartnershipDao;
import com.inttra.mercury.partnerships.service.PartnershipInttraService;
import com.inttra.mercury.partnerships.service.PartnershipService;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.exceptions.PersistenceException;

import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Singleton;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.ForbiddenException;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import static com.inttra.mercury.util.CommonConstants.COMPANY_USER_ADMIN_ROLE;
import static com.inttra.mercury.util.CommonConstants.INTTRA_COMPANY_ID;
import static com.inttra.mercury.util.CommonConstants.NETWORK_ADMIN_ROLE;

@Singleton
@Path("/partnerships")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Slf4j
public class PartnershipResource {

    private final PartnershipDao partnershipDao;
    private final NetworkParticipantService networkParticipantService;

    private final PartnershipService partnershipService;

    @Inject
    public PartnershipResource(PartnershipDao partnershipDao, NetworkParticipantService networkParticipantService,
                               PartnershipService partnershipService) {
        this.partnershipDao = partnershipDao;
        this.networkParticipantService = networkParticipantService;
        this.partnershipService = partnershipService;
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
    @Path("/list/{sourceParticipantId}")
    @RolesAllowed( {NETWORK_ADMIN_ROLE, COMPANY_USER_ADMIN_ROLE})
    public List<PartnershipView> getPartnershipViews(@Context SecurityContext securityContext,  @PathParam("sourceParticipantId") Integer sourceParticipantId) {
        InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
        validateLoggedInPrincipal(loggedInUser, sourceParticipantId);
        List<Partnership> partnerships = partnershipDao.getPartnershipDetails(sourceParticipantId);
        if (partnerships == null || partnerships.isEmpty()) {
            throw new WebApplicationException(Response.Status.NOT_FOUND);
        }
        return partnerships.stream().filter(Objects::nonNull)
                .map(this::getPartnershipView).collect(Collectors.toList());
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
    @RolesAllowed({NETWORK_ADMIN_ROLE, COMPANY_USER_ADMIN_ROLE})
    public List<PartnershipView> addParticipantPartnerships(@Context SecurityContext securityContext, @NotNull @NotEmpty List<Partnership> partnerships) {
        try {
            final InttraPrincipal principal = (InttraPrincipal) securityContext.getUserPrincipal();
            partnerships.forEach(partnership -> validatePartnerShip(principal, partnership));
            List<Partnership> partnershipAdded = partnershipService.addParticipantPartnerships(principal, partnerships);
            return partnershipAdded.stream().map(this::getPartnershipView).collect(Collectors.toList());
        } catch (PersistenceException pe) {
            throw new WebApplicationException(pe.getMessage(), Response.Status.BAD_REQUEST);
        }
    }

    @DELETE
    @Timed
    @RolesAllowed({NETWORK_ADMIN_ROLE, COMPANY_USER_ADMIN_ROLE})
    public void deleteParticipantPartnership(@Context SecurityContext securityContext, Partnership partnership) {
        final InttraPrincipal principal = (InttraPrincipal) securityContext.getUserPrincipal();
        validatePartnerShip(principal, partnership);
        if (partnership == null ||
                partnership.getSourceNetworkParticipantId() == null || partnership.getSourceNetworkParticipantId().equals(0) ||
                partnership.getTargetNetworkParticipantId() == null || partnership.getTargetNetworkParticipantId().equals(0)) {
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        }
        validatePartnerShip(principal, partnership);
        partnershipService.deleteParticipantPartnerships(principal, partnership);
    }


    private PartnershipView getPartnershipView(Partnership partnership) {
        NetworkParticipant partnerNetworkParticipant = networkParticipantService.getNetworkParticipantById(partnership.getTargetNetworkParticipantId())
                .orElseThrow(() -> new NotFoundException("Participant not found for Target NpId -> " + partnership.getTargetNetworkParticipantId()));
        return PartnershipView.builder()
                .networkParticipant(partnerNetworkParticipant)
                .lastModifiedDate(partnership.getLastModifiedDateUtc())
                .lastModifiedBy(partnership.getLastModifiedBy())
                .build();
    }

    private void validatePartnerShip(InttraPrincipal loggedInUser, Partnership partnership) {
        if(partnership == null) {
            throw new IllegalArgumentException("Partnership cannot be null");
        }

        NetworkParticipant sourceNetworkParticipant = networkParticipantService.getNetworkParticipantById(partnership.getSourceNetworkParticipantId()).orElse(null);
        if(partnership.getSourceNetworkParticipantId() == null
                || partnership.getSourceNetworkParticipantId() <= 0
                || sourceNetworkParticipant == null) {
            throw new IllegalArgumentException("Invalid sourceNetwork participantId: " + partnership.getSourceNetworkParticipantId());
        }
        validateLoggedInPrincipal(loggedInUser, sourceNetworkParticipant);

        if(partnership.getTargetNetworkParticipantId() == null
                || partnership.getTargetNetworkParticipantId() <= 0
                || networkParticipantService.getNetworkParticipantById(partnership.getTargetNetworkParticipantId()).isEmpty()) {
            throw new IllegalArgumentException("Invalid Target participantId: " + partnership.getSourceNetworkParticipantId());
        }
    }

    private void validateLoggedInPrincipal(InttraPrincipal loggedInUser, Integer sourceParticipantId) {
        NetworkParticipant np = networkParticipantService.getNetworkParticipantById(sourceParticipantId).orElse(null);
        if(np == null) {
            throw new IllegalArgumentException("Invalid sourceParticipantId");
        }
       validateLoggedInPrincipal(loggedInUser, np);
    }

    private void validateLoggedInPrincipal(InttraPrincipal loggedInUser, NetworkParticipant sourceNetworkParticipant) {
        if(!(INTTRA_COMPANY_ID.equalsIgnoreCase(loggedInUser.getCompanyId().toString()) || loggedInUser.getCompanyId().equals(sourceNetworkParticipant.getInttraCompanyId()))) {
            throw new ForbiddenException("User not allowed");
        }
    }
}

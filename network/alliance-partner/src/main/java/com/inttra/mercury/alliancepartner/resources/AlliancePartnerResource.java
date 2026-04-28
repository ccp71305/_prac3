package com.inttra.mercury.alliancepartner.resources;

import org.apache.commons.lang3.StringUtils;

import com.inttra.mercury.alliancepartner.model.AlliancePartner;
import com.inttra.mercury.alliancepartner.model.AlliancePartnerExportRequest;
import com.inttra.mercury.alliancepartner.model.AlliancePartnerType;
import com.inttra.mercury.alliancepartner.model.Partnership;
import com.inttra.mercury.alliancepartner.services.AlliancePartnerService;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.networkparticipant.service.provider.mercury.MercuryCompanyService;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;

import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import jakarta.ws.rs.core.StreamingOutput;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.List;

import static com.inttra.mercury.user.utils.Constants.INTTRA_COMPANY_ID;

@Singleton
@Path("/alliance-partner")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class AlliancePartnerResource {

    private static final String APPLICATION_EXCEL = "application/vnd.ms-excel";
    private static final String ALLIANCE_PARTNER_EXPORT_FILE_NAME = "AlliancePartnerExport-";
    private static final String ALLIANCE_PARTNER_EXPORT_FILE_EXTENSION = ".xlsx";

    private final AlliancePartnerService alliancePartnerService;
    private final MercuryCompanyService mercuryCompanyService;

    @Inject
    public AlliancePartnerResource(AlliancePartnerService alliancePartnerService,MercuryCompanyService mercuryCompanyService) {
        this.alliancePartnerService = alliancePartnerService;
        this.mercuryCompanyService = mercuryCompanyService;
    }

    public AlliancePartnerService getAlliancePartnerService() {
        return alliancePartnerService;
    }

    @GET
    @Path("/{id}")
    public AlliancePartner getAlliancePartner(@Context SecurityContext securityContext,
            @PathParam("id") Integer id) {
        return alliancePartnerService.getAlliancePartner(id);
    }

        @PUT
        @Path("/export")
        @Consumes(MediaType.APPLICATION_JSON)
        @Produces({APPLICATION_EXCEL, MediaType.APPLICATION_JSON})
        public Response exportAlliancePartnerData(@Context SecurityContext securityContext,
            AlliancePartnerExportRequest exportRequest) {
            InttraPrincipal principal = (InttraPrincipal) securityContext.getUserPrincipal();
            if (!INTTRA_COMPANY_ID.equalsIgnoreCase(principal.getCompanyId().toString())) {
                throw new WebApplicationException(Response.Status.FORBIDDEN);
            }

        StreamingOutput streamingOutput = alliancePartnerService.getAlliancePartnerDataToExport(
            exportRequest != null ? exportRequest.getAlliancePartnerIds() : null);
        String fileName = ALLIANCE_PARTNER_EXPORT_FILE_NAME
            + LocalDateTime.now(ZoneOffset.UTC).format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
            + ALLIANCE_PARTNER_EXPORT_FILE_EXTENSION;

        return Response.ok(streamingOutput)
            .header("Content-Type", APPLICATION_EXCEL)
            .header("Content-Disposition", "attachment; filename=" + fileName)
            .build();
        }

    @GET
    @Path("/search")
    public List<AlliancePartner> searchAlliancePartner(@Context SecurityContext securityContext,
            @QueryParam("partnerCompanyId") Integer partnerCompanyId,
            @QueryParam("partnerCompanyName") String partnerCompanyName,
            @QueryParam("country") String country,
            @QueryParam("city") String city,
            @QueryParam("associatedCompanyId") Integer associatedCompanyId,
            @QueryParam("associatedCompanyName") String associatedCompanyName) {
        return alliancePartnerService.searchAlliancePartner(
                partnerCompanyId,
                StringUtils.trimToNull(partnerCompanyName),
                StringUtils.trimToNull(country),
                StringUtils.trimToNull(city),
                associatedCompanyId,
                StringUtils.trimToNull(associatedCompanyName));
    }
    @GET
    @Path("/partnerships")
    public List<Partnership> getPartnerships(@Context SecurityContext securityContext,
            @QueryParam("inttraCompanyId") Integer inttraCompanyId,
            @QueryParam("networkParticipantId") Integer networkParticipantId) {
        if (inttraCompanyId == null && networkParticipantId == null) {
            throw new IllegalArgumentException("Either inttraCompanyId or networkParticipantId must be provided");
        }
        return alliancePartnerService.getPartnerships(inttraCompanyId, networkParticipantId);
    }
    @PUT
    @Path("/{alliancePartnerId}/mapPartners")
    @RolesAllowed({"COMMERCIAL_ENTITY_PARTNER_MGR"})
    public AlliancePartner mapPartners(@Context SecurityContext securityContext,
            @PathParam("alliancePartnerId") Integer alliancePartnerId,
            AlliancePartner alliancePartner) {
        InttraPrincipal principal = (InttraPrincipal) securityContext.getUserPrincipal();
        return alliancePartnerService.mapPartners(alliancePartnerId, alliancePartner, principal);
    }

    @DELETE
    @Path("/{alliancePartnerId}/demapPartners/{networkParticipantId}")
    @RolesAllowed({"COMMERCIAL_ENTITY_PARTNER_MGR"})
    public AlliancePartner demapPartners(@Context SecurityContext securityContext,
            @PathParam("alliancePartnerId") Integer alliancePartnerId,
            @PathParam("networkParticipantId") Integer networkParticipantId) {
        InttraPrincipal principal = (InttraPrincipal) securityContext.getUserPrincipal();
        return alliancePartnerService.demapPartners(alliancePartnerId, networkParticipantId, principal);
    }

    @POST
    @RolesAllowed({"COMMERCIAL_ENTITY_PARTNER_MGR"})
    public AlliancePartner createAlliancePartner(@Context SecurityContext securityContext,
            AlliancePartner alliancePartner) {
        InttraPrincipal principal = (InttraPrincipal) securityContext.getUserPrincipal();
        validateAlliancePartner(alliancePartner);
        return alliancePartnerService.createAlliancePartner(alliancePartner, principal);
    }

    @PUT
    @Path("/{alliancePartnerId}")
    @RolesAllowed({"COMMERCIAL_ENTITY_PARTNER_MGR"})
    public AlliancePartner editAlliancePartner(@Context SecurityContext securityContext,
            @PathParam("alliancePartnerId") Integer alliancePartnerId,
            AlliancePartner alliancePartner) {
        InttraPrincipal principal = (InttraPrincipal) securityContext.getUserPrincipal();
        validateAlliancePartnerTypeForEdit(alliancePartner);
        return alliancePartnerService.editAlliancePartner(alliancePartnerId, alliancePartner, principal);
    }

    private void validateAlliancePartner(AlliancePartner alliancePartner) {
        if (alliancePartner.getNetworkParticipant() == null) {
            throw new IllegalArgumentException("NetworkParticipant must not be null");
        }
        if(alliancePartner.getNetworkParticipant().getId() <= 0) {
            throw new IllegalArgumentException("NetworkParticipant must have a valid id");
        }
        if (alliancePartner.getAlliancePartnerType() == null || StringUtils.isBlank(alliancePartner.getAlliancePartnerType())) {
            throw new IllegalArgumentException("AlliancePartnerType must be provided");
        }

       NetworkParticipant networkParticipant = mercuryCompanyService.getNetworkParticipantById(alliancePartner.getNetworkParticipant().getId());
    
       if( networkParticipant == null) {
            throw new IllegalArgumentException("NetworkParticipant with id " + alliancePartner.getNetworkParticipant().getId() + " does not exist");    

       }
       if (!"Active".equalsIgnoreCase(networkParticipant.getStatus())) {
            throw new IllegalArgumentException("NetworkParticipant with id " + alliancePartner.getNetworkParticipant().getId() + " is not active");
        
       }

       alliancePartner.setNetworkParticipant(networkParticipant);
       if(!AlliancePartnerType.isValid(alliancePartner.getAlliancePartnerType())) {
            throw new IllegalArgumentException("Invalid AlliancePartnerType: " + alliancePartner.getAlliancePartnerType());
       }else{
            alliancePartner.setAlliancePartnerType(AlliancePartnerType.normalize(alliancePartner.getAlliancePartnerType()));
       }

       // Check if an alliance partner already exists for this network participant and type
       AlliancePartner existingAlliancePartner = alliancePartnerService.findAlliancePartnerByNetworkParticipantIdAndType(
           alliancePartner.getNetworkParticipant().getId(), 
           alliancePartner.getAlliancePartnerType());
       
       if (existingAlliancePartner != null) {
           throw new IllegalArgumentException("An alliance partner already exists for network participant " + 
               alliancePartner.getNetworkParticipant().getId() + " with type " + alliancePartner.getAlliancePartnerType());
       }
    }

    private void validateAlliancePartnerTypeForEdit(AlliancePartner alliancePartner) {
        if (alliancePartner == null) {
            throw new IllegalArgumentException("AlliancePartner payload must be provided");
        }
        if (alliancePartner.getAlliancePartnerType() == null || StringUtils.isBlank(alliancePartner.getAlliancePartnerType())) {
            throw new IllegalArgumentException("AlliancePartnerType must be provided");
        }
        if (!AlliancePartnerType.isValid(alliancePartner.getAlliancePartnerType())) {
            throw new IllegalArgumentException("Invalid AlliancePartnerType: " + alliancePartner.getAlliancePartnerType());
        }
        alliancePartner.setAlliancePartnerType(AlliancePartnerType.normalize(alliancePartner.getAlliancePartnerType()));
    }
}

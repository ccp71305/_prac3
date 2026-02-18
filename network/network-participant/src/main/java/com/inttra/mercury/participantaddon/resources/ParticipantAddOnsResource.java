
package com.inttra.mercury.participantaddon.resources;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.QueryParam;

import java.util.Collections;
import java.util.List;

import org.apache.commons.lang3.StringUtils;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Context;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.participantaddon.model.ParticipantAddOn;
import com.inttra.mercury.participantaddon.model.ParticipantAddOnType;
import com.inttra.mercury.participantaddon.model.ParticipantAddOnTypeAttribute;
import com.inttra.mercury.participantaddon.service.ParticipantAddOnsService;
import com.inttra.mercury.participantaddon.util.ParticipantAddOnUtils;

import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import jakarta.ws.rs.core.MediaType;
import lombok.extern.slf4j.Slf4j;
import jakarta.inject.Singleton;
import static com.inttra.mercury.user.utils.Constants.INTTRA_COMPANY_ID;

@Singleton
@Path("/participant/addons")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Slf4j
public class ParticipantAddOnsResource {

    private final ParticipantAddOnsService participantAddOnsService;

    @Inject
    public ParticipantAddOnsResource(ParticipantAddOnsService participantAddOnsService) {
        this.participantAddOnsService = participantAddOnsService;
    }

    @POST
    @RolesAllowed({"NETWORK_ADMIN"})
    public ParticipantAddOn addParticipantAddOn(@Context SecurityContext securityContext,
            ParticipantAddOn participantAddon) {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        if (!INTTRA_COMPANY_ID.equalsIgnoreCase(inttraPrincipal.getCompanyId().toString())) {
            throw new WebApplicationException(Response.Status.UNAUTHORIZED);
        }
        ParticipantAddOn participantAddOn = participantAddOnsService.saveParticipantAddOn(participantAddon,
                inttraPrincipal);
        ParticipantAddOnUtils.setEffectiveStatus(participantAddOn);
        return participantAddOn;
    }

    @GET
    public List<ParticipantAddOn> getParticipantAddOnsbyAddOnType(
            @QueryParam("inttraCompanyId") Integer inttraCompanyId,
            @QueryParam("addOnType") String addOnType,
            @QueryParam("networkParticipantId") Integer networkParticipantId) {

        if ((inttraCompanyId == null || inttraCompanyId <= 0)
                && (networkParticipantId == null || networkParticipantId <= 0)) {
            throw new WebApplicationException("inttraCompanyId or networkParticipantId is required",
                    Response.Status.BAD_REQUEST);
        }

        if (StringUtils.isNotEmpty(addOnType)) {

            ParticipantAddOnType participantAddOnType = participantAddOnsService.getParticipantAddOnType(addOnType);
            if (participantAddOnType == null) {
                throw new WebApplicationException("Invalid addOnType", Response.Status.BAD_REQUEST);
            }
            ParticipantAddOn participantAddOn = null;
            if ((inttraCompanyId != null && inttraCompanyId > 0)) {
                participantAddOn = participantAddOnsService.findParticipantAddOnsByCompanyIdAndAddOnType(
                        inttraCompanyId,
                        participantAddOnType.getId());
            } else if (networkParticipantId != null && networkParticipantId > 0) {
                participantAddOn = participantAddOnsService.findParticipantAddOnsByNetworkParticipantIdAndAddOnType(
                        networkParticipantId, participantAddOnType.getId());
            }
            if (participantAddOn != null) {
                return List.of(participantAddOn);
            } else {
                return Collections.emptyList();
            }
        } else {
            List<ParticipantAddOn> participantAddOns = participantAddOnsService.findParticipantAddOns(inttraCompanyId,
                    networkParticipantId);
            return participantAddOns;

        }
    }

    @DELETE
    @RolesAllowed({"NETWORK_ADMIN"})
    @jakarta.ws.rs.Path("/{networkParticipantId}/{addOnType}")
    public Response deleteParticipantAddon(@Context SecurityContext securityContext,@PathParam("networkParticipantId") Integer networkParticipantId, @PathParam("addOnType") String addOnType) {
         InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();

        if (networkParticipantId == null || networkParticipantId <= 0) {
            throw new WebApplicationException("networkParticipantId is required", Response.Status.BAD_REQUEST);
        }
         if (StringUtils.isEmpty(addOnType)) {
            throw new WebApplicationException("addOnType is required", Response.Status.BAD_REQUEST);
        }
          if (!INTTRA_COMPANY_ID.equalsIgnoreCase(inttraPrincipal.getCompanyId().toString())) {
            throw new WebApplicationException(Response.Status.UNAUTHORIZED);
        }
        participantAddOnsService.deleteByNetworkParticipantIdAndAddOnId(networkParticipantId, addOnType,inttraPrincipal);
        return Response.noContent().build();
    }

    @PUT
    @Path("/{networkParticipantId}")
    @RolesAllowed({"NETWORK_ADMIN"})
    public ParticipantAddOn updateParticipantAddOn(@Context SecurityContext securityContext,
            @PathParam("networkParticipantId") Integer networkParticipantId,
            ParticipantAddOn participantAddOn) {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        if (!INTTRA_COMPANY_ID.equalsIgnoreCase(inttraPrincipal.getCompanyId().toString())) {
            throw new WebApplicationException(Response.Status.UNAUTHORIZED);
        }
        if (participantAddOn == null) {
            throw new WebApplicationException("ParticipantAddOn is required", Response.Status.BAD_REQUEST);
        }
        if (networkParticipantId == null || networkParticipantId <= 0) {
            throw new WebApplicationException("networkParticipantId is required", Response.Status.BAD_REQUEST);
        }
        if (StringUtils.isEmpty(participantAddOn.getAddOnType())) {
            throw new WebApplicationException("addOnType is required", Response.Status.BAD_REQUEST);
        }
        if(StringUtils.isEmpty(participantAddOn.getStatus())) {
            throw new WebApplicationException("status is required", Response.Status.BAD_REQUEST);
        }
        if (participantAddOn.getNetworkParticipantId() != null && 
            !participantAddOn.getNetworkParticipantId().equals(networkParticipantId)) {
            throw new WebApplicationException("networkParticipantId in payload does not match path parameter", 
                Response.Status.BAD_REQUEST);
        }
        
        ParticipantAddOn returnValue = participantAddOnsService.updateParticipantAddOn(networkParticipantId, participantAddOn, inttraPrincipal);
        ParticipantAddOnUtils.setEffectiveStatus(returnValue);
        return returnValue;
    }

    @GET
    @Path("/{addOnType}/attributes")
    public List<ParticipantAddOnTypeAttribute> getAddOnTypeAttributes(@PathParam("addOnType") String addOnType, @QueryParam("attributeType") String attributeType) {
        if (StringUtils.isBlank(addOnType)) {
            throw new WebApplicationException("addOnType is required", Response.Status.BAD_REQUEST);
        }
         List<ParticipantAddOnTypeAttribute> attributes = participantAddOnsService.getAddOnTypeAttributes(addOnType);
        if (StringUtils.isNotBlank(attributeType)) {
            attributes = attributes.stream()
                    .filter(attr -> attributeType.equalsIgnoreCase(attr.getAddOnTypeAttribute()))
                    .toList();
        }
        return attributes;
    }

    @POST
    @RolesAllowed({"NETWORK_ADMIN"})
    @Path("/{addOnType}/attributes")
    public ParticipantAddOnTypeAttribute addAddOnTypeAttribute(
            @Context SecurityContext securityContext,
            @PathParam("addOnType") String addOnType,
            ParticipantAddOnTypeAttribute attribute) {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        if (!INTTRA_COMPANY_ID.equalsIgnoreCase(inttraPrincipal.getCompanyId().toString())) {
            throw new WebApplicationException(Response.Status.UNAUTHORIZED);
        }
        if (StringUtils.isBlank(addOnType)) {
            throw new WebApplicationException("addOnType is required", Response.Status.BAD_REQUEST);
        }
        if (attribute == null) {
            throw new WebApplicationException("attribute is required", Response.Status.BAD_REQUEST);
        }
        if (StringUtils.isBlank(attribute.getAddOnTypeAttribute())) {
            throw new WebApplicationException("addOnTypeAttribute is required", Response.Status.BAD_REQUEST);
        }
        if (StringUtils.isBlank(attribute.getValue())) {
            throw new WebApplicationException("value is required", Response.Status.BAD_REQUEST);
        }
        return participantAddOnsService.addAddOnTypeAttribute(addOnType, attribute, inttraPrincipal);
    }

    @DELETE
    @RolesAllowed({"NETWORK_ADMIN"})
    @Path("/{addOnType}/attributes/{id}")
    public Response deleteAddOnTypeAttribute(
            @Context SecurityContext securityContext,
            @PathParam("addOnType") String addOnType,
            @PathParam("id") Integer id) {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        if (!INTTRA_COMPANY_ID.equalsIgnoreCase(inttraPrincipal.getCompanyId().toString())) {
            throw new WebApplicationException(Response.Status.UNAUTHORIZED);
        }
        if (StringUtils.isBlank(addOnType)) {
            throw new WebApplicationException("addOnType is required", Response.Status.BAD_REQUEST);
        }
        if (id == null || id <= 0) {
            throw new WebApplicationException("id is required", Response.Status.BAD_REQUEST);
        }
        participantAddOnsService.deleteAddOnTypeAttribute(addOnType, id, inttraPrincipal);
        return Response.noContent().build();
    }
}

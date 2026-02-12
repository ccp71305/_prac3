
package com.inttra.mercury.participantaddon.service;

import java.time.format.DateTimeFormatter;
import java.time.LocalDateTime;

import java.util.Date;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.mybatis.guice.transactional.Transactional;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.service.provider.mercury.MercuryCompanyService;
import com.inttra.mercury.participantaddon.model.ParticipantAddOn;
import com.inttra.mercury.participantaddon.persistence.ParticipantAddOnsDao;
import com.inttra.mercury.participantaddon.model.ParticipantAddOnType;
import com.inttra.mercury.participantaddon.model.ParticipantAddonStatusType;
import com.inttra.mercury.participantaddon.model.ParticipantAddOnTypeAttributeType;
import com.inttra.mercury.participantaddon.model.ParticipantAddOnAttribute;

import jakarta.inject.Inject;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class ParticipantAddOnsService {
    private final ParticipantAddOnsDao participantAddOnsDao;
    private final MercuryCompanyService mercuryCompanyService;

    public static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd:hh:mm:ss");

    @Inject
    public ParticipantAddOnsService(ParticipantAddOnsDao participantAddOnsDao,
            MercuryCompanyService mercuryCompanyService) {
        this.participantAddOnsDao = participantAddOnsDao;
        this.mercuryCompanyService = mercuryCompanyService;
    }

    public int insertParticipantAddOnAttribute(ParticipantAddOnAttribute attribute) {
        return participantAddOnsDao.insertParticipantAddOnAttribute(attribute);
    }

    public ParticipantAddOnType getParticipantAddOnType(String addOnType) {
        return participantAddOnsDao.getByAddOnType(addOnType);
    }

    @Transactional
    public ParticipantAddOn saveParticipantAddOn(ParticipantAddOn participantAddon, InttraPrincipal inttraPrincipal) {
        validateParticipantAddOn(participantAddon, inttraPrincipal);
        participantAddon.setCreatedBy(inttraPrincipal.calcFullName());
        participantAddon.setCreatedDate(new Date());
        participantAddOnsDao.insertParticipantAddOn(participantAddon);

        if (participantAddon.getAttributes() != null && !participantAddon.getAttributes().isEmpty()) {
            for (ParticipantAddOnAttribute attr : participantAddon.getAttributes()) {
                attr.setAddOnId(participantAddon.getId());
                participantAddOnsDao.insertParticipantAddOnAttribute(attr);

            }

        }

        return participantAddon;

    }

    public void validateParticipantAddOn(ParticipantAddOn participantAddon, InttraPrincipal inttraPrincipal) {

        if (StringUtils.isEmpty(participantAddon.getAddOnType())) {
            throw new WebApplicationException("addOnType is required", Response.Status.BAD_REQUEST);
        }
        if (participantAddon.getNetworkParticipantId() == null || participantAddon.getNetworkParticipantId() <= 0) {
            throw new WebApplicationException("networkParticipantId is required", Response.Status.BAD_REQUEST);
        }
        if (StringUtils.isEmpty(participantAddon.getStatus())) {
            throw new WebApplicationException("status is required", Response.Status.BAD_REQUEST);
        }

        ParticipantAddOnType participantAddOnType = participantAddOnsDao
                .getByAddOnType(participantAddon.getAddOnType().trim());
        if (participantAddOnType == null) {
            throw new WebApplicationException("Invalid addOnType", Response.Status.BAD_REQUEST);
        }
        if (participantAddOnType.getIsActive() == null || !participantAddOnType.getIsActive()) {
            throw new WebApplicationException("addOnType is not active", Response.Status.BAD_REQUEST);

        }

        NetworkParticipant networkParticipant = mercuryCompanyService
                .getNetworkParticipantById(participantAddon.getNetworkParticipantId());
        if (networkParticipant == null) {
            throw new WebApplicationException("Invalid networkParticipantId", Response.Status.BAD_REQUEST);
        }
        if (!"Active".equalsIgnoreCase(networkParticipant.getStatus())) {
            throw new WebApplicationException("Network participant is not active", Response.Status.BAD_REQUEST);

        }

        if (!ParticipantAddonStatusType.isValid(participantAddon.getStatus())) {
            throw new WebApplicationException("Invalid status value", Response.Status.BAD_REQUEST);
        }
        validateAddOnAttributes(participantAddon, participantAddOnType);
        populateParticipantAddOn(participantAddon, participantAddOnType, networkParticipant, inttraPrincipal);

    }

    /**
     * Validates the attributes of the ParticipantAddOn against the
     * ParticipantAddOnType.
     * This is a placeholder; implement attribute validation logic as needed.
     */
    private void validateAddOnAttributes(ParticipantAddOn participantAddon, ParticipantAddOnType participantAddOnType) {

        List<ParticipantAddOnAttribute> attributes = participantAddon.getAttributes();
        if (attributes == null || attributes.isEmpty()) {
            return; // No attributes to validate
        }
        for (ParticipantAddOnAttribute attr : participantAddon.getAttributes()) {
            if (!ParticipantAddOnTypeAttributeType.isValid(attr.getAddOnAttributeType())) {
                throw new WebApplicationException("Invalid attribute name: " + attr.getAddOnAttributeType(),
                        Response.Status.BAD_REQUEST);
            }
        }

        if (participantAddon.getStatus().equalsIgnoreCase(ParticipantAddonStatusType.DECLINED.getValue())) {
            boolean validCancellationReasonProvided = false;
            for (ParticipantAddOnAttribute attr : participantAddon.getAttributes()) {
                if (ParticipantAddOnTypeAttributeType.CANCELLATION_REASON.getValue()
                        .equalsIgnoreCase(attr.getAddOnAttributeType())) {
                    if (attr.getValue() != null && !StringUtils.isEmpty(attr.getValue().toString())) {
                        validCancellationReasonProvided = true;
                        break;
                    }
                }
            }
            if (!validCancellationReasonProvided) {
                throw new WebApplicationException("Cancellation reason is required", Response.Status.BAD_REQUEST);
            }

        } else {
            // For statuses other than DECLINED, ensure that cancellation reason is not
            // provided
            for (ParticipantAddOnAttribute attr : participantAddon.getAttributes()) {
                if (ParticipantAddOnTypeAttributeType.CANCELLATION_REASON.getValue()
                        .equalsIgnoreCase(attr.getAddOnAttributeType())) {
                    if (attr.getValue() != null && !StringUtils.isEmpty(attr.getValue().toString())) {
                        throw new WebApplicationException(
                                "Cancellation reason should not be provided for status: "
                                        + participantAddon.getStatus(),
                                Response.Status.BAD_REQUEST);
                    }
                }
            }
        }

    }

    private void populateParticipantAddOn(ParticipantAddOn participantAddon, ParticipantAddOnType participantAddOnType,
            NetworkParticipant networkParticipant, InttraPrincipal inttraPrincipal) {
        Date currentDate = new Date();
        participantAddon.setAddOnTypeId(participantAddOnType.getId());
        participantAddon.setNetworkParticipantId(networkParticipant.getId());
        participantAddon.setLastModifiedBy(inttraPrincipal.calcFullName());
        participantAddon.setLastModifiedDate(currentDate);
        participantAddon.setStatus(ParticipantAddonStatusType.fromString(participantAddon.getStatus()).getValue());
        if ((participantAddon.getAttributes() == null)) {
            participantAddon.setAttributes(new java.util.ArrayList<>());
        }
        if (participantAddon.getStatus().equalsIgnoreCase(ParticipantAddonStatusType.ENROLLED.getValue())) {
            ParticipantAddOnAttribute enrolledDateAttr = new ParticipantAddOnAttribute();
            enrolledDateAttr.setAddOnAttributeType(ParticipantAddOnTypeAttributeType.ENROLLED_DATE.getValue());
            enrolledDateAttr.setValue(DATE_TIME_FORMATTER.format(LocalDateTime.now()));
            participantAddon.getAttributes().add(enrolledDateAttr);
        } else if (participantAddon.getStatus().equalsIgnoreCase(ParticipantAddonStatusType.DECLINED.getValue())) {
            ParticipantAddOnAttribute declinedDateAttr = new ParticipantAddOnAttribute();
            declinedDateAttr.setAddOnAttributeType(ParticipantAddOnTypeAttributeType.DECLINED_DATE.getValue());
            declinedDateAttr.setValue(DATE_TIME_FORMATTER.format(LocalDateTime.now()));
            participantAddon.getAttributes().add(declinedDateAttr);

        } else if (participantAddon.getStatus().equalsIgnoreCase(ParticipantAddonStatusType.CONFIRMED.getValue())) {
            ParticipantAddOnAttribute confirmedDateAttr = new ParticipantAddOnAttribute();
            confirmedDateAttr.setAddOnAttributeType(ParticipantAddOnTypeAttributeType.CONFIRMED_DATE.getValue());
            confirmedDateAttr.setValue(DATE_TIME_FORMATTER.format(LocalDateTime.now()));
            participantAddon.getAttributes().add(confirmedDateAttr);
        }

        for (ParticipantAddOnAttribute attr : participantAddon.getAttributes()) {
            attr.setLastModifiedBy(inttraPrincipal.calcFullName());
            attr.setCreatedBy(inttraPrincipal.calcFullName());
            attr.setCreatedDate(currentDate);
            attr.setLastModifiedDate(currentDate);
            attr.setLastModifiedBy(inttraPrincipal.calcFullName());
        }
    }

    public ParticipantAddOn findParticipantAddOnsByCompanyIdAndAddOnType(Integer inttraCompanyId, Integer id) {

        NetworkParticipant networkParticipant = mercuryCompanyService.getNetworkParticipantByInttraCompanyId(String.valueOf(inttraCompanyId));
        if (networkParticipant == null) {
            throw new WebApplicationException("Invalid inttraCompanyId", Response.Status.BAD_REQUEST);
        }
        ParticipantAddOn participantAddOn = participantAddOnsDao.findByNetworkParticipantIdAndAddOnType(networkParticipant.getId(), id);
     
        return participantAddOn;
    }

     public ParticipantAddOn findParticipantAddOnsByNetworkParticipantIdAndAddOnType(Integer networkParticipantId, Integer id) {

        NetworkParticipant networkParticipant = mercuryCompanyService.getNetworkParticipantById(networkParticipantId);
        if (networkParticipant == null) {
            throw new WebApplicationException("Invalid networkParticipantId", Response.Status.BAD_REQUEST);
        }
        ParticipantAddOn participantAddOn = participantAddOnsDao.findByNetworkParticipantIdAndAddOnType(networkParticipant.getId(), id);
     
        return participantAddOn;
    }

     public List<ParticipantAddOn> findParticipantAddOns(Integer inttraCompanyId, Integer networkParticipantId) {
        
        if(inttraCompanyId != null && inttraCompanyId > 0) {
            NetworkParticipant networkParticipant = mercuryCompanyService.getNetworkParticipantByInttraCompanyId(String.valueOf(inttraCompanyId));
            if (networkParticipant == null) {
                throw new WebApplicationException("Invalid inttraCompanyId", Response.Status.BAD_REQUEST);
            }
            return participantAddOnsDao.findByNetworkParticipantId(networkParticipant.getId());
        } else if (networkParticipantId != null && networkParticipantId > 0) {
            NetworkParticipant networkParticipant = mercuryCompanyService.getNetworkParticipantById(networkParticipantId);
            if (networkParticipant == null) {
                throw new WebApplicationException("Invalid networkParticipantId", Response.Status.BAD_REQUEST);
            }
            return participantAddOnsDao.findByNetworkParticipantId(networkParticipant.getId());
        } else {
            throw new WebApplicationException("inttraCompanyId or networkParticipantId is required", Response.Status.BAD_REQUEST);

        }
     }

     public void deleteByNetworkParticipantIdAndAddOnId(Integer networkParticipantId,String addOnType) {
            ParticipantAddOnType participantAddOnType = participantAddOnsDao.getByAddOnType(addOnType);
            if(participantAddOnType == null) {
                throw new WebApplicationException("Invalid addOnType", Response.Status.BAD_REQUEST);
            }
             NetworkParticipant networkParticipant = mercuryCompanyService.getNetworkParticipantById(networkParticipantId);
             if (networkParticipant == null) {
                throw new WebApplicationException("Invalid networkParticipantId", Response.Status.BAD_REQUEST);

            }
        ParticipantAddOn participantAddOn = participantAddOnsDao.findByNetworkParticipantIdAndAddOnType(networkParticipantId, participantAddOnType.getId());
        if (participantAddOn == null) {
            throw new WebApplicationException("Addon not found for this networkParticipantId and addOnType", Response.Status.BAD_REQUEST);
        }
         participantAddOnsDao.deleteByNetworkParticipantIdAndAddOnId(networkParticipantId,participantAddOn.getId());
     }

}

package com.inttra.mercury.participantaddon.service;

import java.time.format.DateTimeFormatter;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

import java.util.Date;
import java.util.List;
import org.apache.commons.lang3.StringUtils;
import org.mybatis.guice.transactional.Transactional;

import com.inttra.mercury.audittrail.model.AuditTrail;
import com.inttra.mercury.audittrail.service.AuditTrailService;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.service.provider.mercury.MercuryCompanyService;
import com.inttra.mercury.participantaddon.model.ParticipantAddOn;
import com.inttra.mercury.participantaddon.persistence.ParticipantAddOnsDao;
import com.inttra.mercury.participantaddon.util.ParticipantAddOnUtils;
import com.inttra.mercury.participantaddon.model.ParticipantAddOnType;
import com.inttra.mercury.participantaddon.model.ParticipantAddonStatusType;
import com.inttra.mercury.participantaddon.model.ParticipantAddOnTypeAttributeType;
import com.inttra.mercury.participantaddon.model.ParticipantAddOnAttribute;
import com.inttra.mercury.participantaddon.model.ParticipantAddOnTypeAttribute;

import jakarta.inject.Inject;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class ParticipantAddOnsService {
    private static final int STATUS_REASON_MAX_LENGTH = 100;

    private final ParticipantAddOnsDao participantAddOnsDao;
    private final MercuryCompanyService mercuryCompanyService;
    private final AuditTrailService auditTrailService;

    public static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd:HH:mm:ss");

    @Inject
    public ParticipantAddOnsService(ParticipantAddOnsDao participantAddOnsDao,
            MercuryCompanyService mercuryCompanyService,
            AuditTrailService auditTrailService) {
        this.participantAddOnsDao = participantAddOnsDao;
        this.mercuryCompanyService = mercuryCompanyService;
        this.auditTrailService = auditTrailService;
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

        

        AuditTrail participantAddOnAuditTrail = AuditTrail.builder()
                .type(ParticipantAddOn.class)
                .displayName("Participant AddOn")
                .entityId(String.valueOf(participantAddon.getNetworkParticipantId()))
                .attributeName(participantAddon.getAddOnType())
                .newValue(participantAddon.getStatus())
                .createdById(inttraPrincipal.getId())
                .createdByName(inttraPrincipal.getName())
                .createdDate(new Date())
                .previousEntity(participantAddon)
                .additionalInfo(ParticipantAddOnUtils.attributesToMap(participantAddon.getAttributes()))
                .build();
        auditTrailService.addAuditTrail(participantAddOnAuditTrail);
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

        // Check if ParticipantAddOn already exists for this networkParticipantId and
        // addOnType
        ParticipantAddOn existingAddOn = participantAddOnsDao.findByNetworkParticipantIdAndAddOnType(
                participantAddon.getNetworkParticipantId(), participantAddOnType.getId());
        if (existingAddOn != null) {
            throw new WebApplicationException(
                    "ParticipantAddOn already exists for this networkParticipantId and addOnType",
                    Response.Status.CONFLICT);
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
     */
    private void validateAddOnAttributes(ParticipantAddOn participantAddOn, ParticipantAddOnType participantAddOnType) {

        // Validate all attributes first - check type and value
        if (participantAddOn.getAttributes() != null && !participantAddOn.getAttributes().isEmpty()) {
            for (ParticipantAddOnAttribute attr : participantAddOn.getAttributes()) {
                if (!ParticipantAddOnTypeAttributeType.isValid(attr.getAddOnAttributeType())) {
                    throw new WebApplicationException("Invalid attribute type: " + attr.getAddOnAttributeType(),
                            Response.Status.BAD_REQUEST);
                }
                // Normalize attribute type to proper enum case
                ParticipantAddOnTypeAttributeType attributeType = ParticipantAddOnTypeAttributeType.fromString(attr.getAddOnAttributeType());
                if (attributeType != null) {
                    attr.setAddOnAttributeType(attributeType.getValue());
                }
                if (attr.getValue() == null || StringUtils.isBlank(attr.getValue().toString())) {
                    throw new WebApplicationException(
                            "Attribute value cannot be null or empty for type: " + attr.getAddOnAttributeType(),
                            Response.Status.BAD_REQUEST);
                }
                // Trim StatusReason values
                if (ParticipantAddOnTypeAttributeType.STATUS_REASON.getValue()
                        .equalsIgnoreCase(attr.getAddOnAttributeType())) {
                    attr.setValue(attr.getValue().toString().trim());
                }
                if (ParticipantAddOnTypeAttributeType.STATUS_REASON.getValue()
                    .equalsIgnoreCase(attr.getAddOnAttributeType())
                    && attr.getValue().toString().length() > STATUS_REASON_MAX_LENGTH) {
                    throw new WebApplicationException(
                        ParticipantAddOnTypeAttributeType.STATUS_REASON.getValue() + " cannot exceed "
                            + STATUS_REASON_MAX_LENGTH + " characters",
                        Response.Status.BAD_REQUEST);
                }
                // Check if backend-populated date fields are provided in the payload
                if (ParticipantAddOnTypeAttributeType.ENROLLED_DATE.getValue()
                        .equalsIgnoreCase(attr.getAddOnAttributeType())
                        || ParticipantAddOnTypeAttributeType.DECLINED_DATE.getValue()
                                .equalsIgnoreCase(attr.getAddOnAttributeType())
                        || ParticipantAddOnTypeAttributeType.CONFIRMED_DATE.getValue()
                                .equalsIgnoreCase(attr.getAddOnAttributeType())) {
                    throw new WebApplicationException(
                            "(EnrolledDate, DeclinedDate, ConfirmedDate) cannot be provided in the payload",
                            Response.Status.BAD_REQUEST);
                }
            }
        }

        // Validate StatusReason if new status is DECLINED
        if (participantAddOn.getStatus().equalsIgnoreCase(ParticipantAddonStatusType.DECLINED.getValue())) {
            boolean validCancellationReasonProvided = false;
            if (participantAddOn.getAttributes() != null && !participantAddOn.getAttributes().isEmpty()) {
                for (ParticipantAddOnAttribute attr : participantAddOn.getAttributes()) {
                    if (ParticipantAddOnTypeAttributeType.STATUS_REASON.getValue()
                            .equalsIgnoreCase(attr.getAddOnAttributeType())) {
                        if (attr.getValue() != null && !StringUtils.isEmpty(attr.getValue().toString())) {
                            validCancellationReasonProvided = true;
                            break;
                        }
                    }
                }
            }
            if (!validCancellationReasonProvided) {
                throw new WebApplicationException(ParticipantAddOnTypeAttributeType.STATUS_REASON.getValue()
                        + " is required when changing status to " + ParticipantAddonStatusType.DECLINED.getValue(),
                        Response.Status.BAD_REQUEST);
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
            enrolledDateAttr.setValue(DATE_TIME_FORMATTER.format(LocalDateTime.now(ZoneOffset.UTC)));
            participantAddon.getAttributes().add(enrolledDateAttr);
        } else if (participantAddon.getStatus().equalsIgnoreCase(ParticipantAddonStatusType.DECLINED.getValue())) {
            ParticipantAddOnAttribute declinedDateAttr = new ParticipantAddOnAttribute();
            declinedDateAttr.setAddOnAttributeType(ParticipantAddOnTypeAttributeType.DECLINED_DATE.getValue());
            declinedDateAttr.setValue(DATE_TIME_FORMATTER.format(LocalDateTime.now(ZoneOffset.UTC)));
            participantAddon.getAttributes().add(declinedDateAttr);

        } else if (participantAddon.getStatus().equalsIgnoreCase(ParticipantAddonStatusType.CONFIRMED.getValue())) {
            ParticipantAddOnAttribute confirmedDateAttr = new ParticipantAddOnAttribute();
            confirmedDateAttr.setAddOnAttributeType(ParticipantAddOnTypeAttributeType.CONFIRMED_DATE.getValue());
            confirmedDateAttr.setValue(DATE_TIME_FORMATTER.format(LocalDateTime.now(ZoneOffset.UTC)));
            participantAddon.getAttributes().add(confirmedDateAttr);
        }

        for (ParticipantAddOnAttribute attr : participantAddon.getAttributes()) {
            if (participantAddon.getId() != null) {
                attr.setAddOnId(participantAddon.getId());
            }
            attr.setLastModifiedBy(inttraPrincipal.calcFullName());
            attr.setCreatedBy(inttraPrincipal.calcFullName());
            attr.setCreatedDate(currentDate);
            attr.setLastModifiedDate(currentDate);
            attr.setLastModifiedBy(inttraPrincipal.calcFullName());
        }
    }

    public ParticipantAddOn findParticipantAddOnsByCompanyIdAndAddOnType(Integer inttraCompanyId, Integer id) {

        NetworkParticipant networkParticipant = mercuryCompanyService
                .getNetworkParticipantByInttraCompanyId(String.valueOf(inttraCompanyId));
        if (networkParticipant == null) {
            throw new WebApplicationException("Invalid inttraCompanyId", Response.Status.BAD_REQUEST);
        }
        ParticipantAddOn participantAddOn = participantAddOnsDao
                .findByNetworkParticipantIdAndAddOnType(networkParticipant.getId(), id);

        return participantAddOn;
    }

    public ParticipantAddOn findParticipantAddOnsByNetworkParticipantIdAndAddOnType(Integer networkParticipantId,
            Integer id) {

        NetworkParticipant networkParticipant = mercuryCompanyService.getNetworkParticipantById(networkParticipantId);
        if (networkParticipant == null) {
            throw new WebApplicationException("Invalid networkParticipantId", Response.Status.BAD_REQUEST);
        }
        ParticipantAddOn participantAddOn = participantAddOnsDao
                .findByNetworkParticipantIdAndAddOnType(networkParticipant.getId(), id);

        return participantAddOn;
    }

    public List<ParticipantAddOn> findParticipantAddOns(Integer inttraCompanyId, Integer networkParticipantId) {

        if (inttraCompanyId != null && inttraCompanyId > 0) {
            NetworkParticipant networkParticipant = mercuryCompanyService
                    .getNetworkParticipantByInttraCompanyId(String.valueOf(inttraCompanyId));
            if (networkParticipant == null) {
                throw new WebApplicationException("Invalid inttraCompanyId", Response.Status.BAD_REQUEST);
            }
            return participantAddOnsDao.findByNetworkParticipantId(networkParticipant.getId());
        } else if (networkParticipantId != null && networkParticipantId > 0) {
            NetworkParticipant networkParticipant = mercuryCompanyService
                    .getNetworkParticipantById(networkParticipantId);
            if (networkParticipant == null) {
                throw new WebApplicationException("Invalid networkParticipantId", Response.Status.BAD_REQUEST);
            }
            return participantAddOnsDao.findByNetworkParticipantId(networkParticipant.getId());
        } else {
            throw new WebApplicationException("inttraCompanyId or networkParticipantId is required",
                    Response.Status.BAD_REQUEST);

        }
    }

    public void deleteByNetworkParticipantIdAndAddOnId(Integer networkParticipantId, String addOnType, InttraPrincipal inttraPrincipal) {
        ParticipantAddOnType participantAddOnType = participantAddOnsDao.getByAddOnType(addOnType);
        if (participantAddOnType == null) {
            throw new WebApplicationException("Invalid addOnType", Response.Status.BAD_REQUEST);
        }
        NetworkParticipant networkParticipant = mercuryCompanyService.getNetworkParticipantById(networkParticipantId);
        if (networkParticipant == null) {
            throw new WebApplicationException("Invalid networkParticipantId", Response.Status.BAD_REQUEST);

        }
        ParticipantAddOn participantAddOn = participantAddOnsDao
                .findByNetworkParticipantIdAndAddOnType(networkParticipantId, participantAddOnType.getId());
        if (participantAddOn == null) {
            throw new WebApplicationException("Addon not found for this networkParticipantId and addOnType",
                    Response.Status.BAD_REQUEST);
        }
        participantAddOnsDao.deleteByNetworkParticipantIdAndAddOnId(networkParticipantId, participantAddOn.getId());
                AuditTrail participantAddOnAuditTrail = AuditTrail.builder()
                .type(ParticipantAddOn.class)
                .displayName("Participant AddOn")
                .entityId(String.valueOf(participantAddOn.getNetworkParticipantId()))
                .attributeName(participantAddOn.getAddOnType())
                .newValue("Deleted AddOn")
                .createdById(inttraPrincipal.getId())
                .createdByName(inttraPrincipal.getName())
                .createdDate(new Date())
                .previousEntity(participantAddOn)
                .additionalInfo(ParticipantAddOnUtils.attributesToMap(participantAddOn.getAttributes()))
                .build();
        auditTrailService.addAuditTrail(participantAddOnAuditTrail);
    }

    @Transactional
    public ParticipantAddOn updateParticipantAddOn(Integer networkParticipantId, ParticipantAddOn participantAddOn,
            InttraPrincipal inttraPrincipal) {
        // Validate the addOnType exists and is active
        ParticipantAddOnType participantAddOnType = participantAddOnsDao
                .getByAddOnType(participantAddOn.getAddOnType().trim());
        if (participantAddOnType == null) {
            throw new WebApplicationException("Invalid addOnType", Response.Status.BAD_REQUEST);
        }
        if (participantAddOnType.getIsActive() == null || !participantAddOnType.getIsActive()) {
            throw new WebApplicationException("addOnType is not active", Response.Status.BAD_REQUEST);
        }

        // Validate networkParticipant exists and is active
        NetworkParticipant networkParticipant = mercuryCompanyService.getNetworkParticipantById(networkParticipantId);
        if (networkParticipant == null) {
            throw new WebApplicationException("Invalid networkParticipantId", Response.Status.BAD_REQUEST);
        }

        // Find existing ParticipantAddOn
        ParticipantAddOn existingAddOn = participantAddOnsDao.findByNetworkParticipantIdAndAddOnType(
                networkParticipantId, participantAddOnType.getId());
        if (existingAddOn == null) {
            throw new WebApplicationException("ParticipantAddOn not found", Response.Status.NOT_FOUND);
        }

        // Validate status if provided
        if (StringUtils.isNotEmpty(participantAddOn.getStatus())) {
            if (!ParticipantAddonStatusType.isValid(participantAddOn.getStatus())) {
                throw new WebApplicationException("Invalid status value", Response.Status.BAD_REQUEST);
            }

            String newStatus = ParticipantAddonStatusType.fromString(participantAddOn.getStatus()).getValue();
            // Check if there's a delta - throw error if status is not changing
            if (newStatus.equalsIgnoreCase(existingAddOn.getStatus())) {
                throw new WebApplicationException(
                        "No status change detected. Status is already: " + existingAddOn.getStatus(),
                        Response.Status.BAD_REQUEST);
            }
        }

        validateAddOnAttributes(participantAddOn, participantAddOnType);
        participantAddOn.setId(existingAddOn.getId());
        participantAddOn.setAddOnTypeId(existingAddOn.getAddOnTypeId());
        participantAddOn.setLastModifiedBy(inttraPrincipal.calcFullName());
        participantAddOn.setLastModifiedDate(new Date());
        populateParticipantAddOn(participantAddOn, participantAddOnType, networkParticipant, inttraPrincipal);

        // Upsert all attributes at once
        participantAddOnsDao.upsertParticipantAddOnAttributes(participantAddOn.getAttributes());

            // Update in database
        participantAddOnsDao.updateParticipantAddOn(participantAddOn);

       ParticipantAddOn returnAddon =participantAddOnsDao.findAddOnByAddOnId(participantAddOn.getId());
        
        AuditTrail participantAddOnAuditTrail = AuditTrail.builder()
                .type(ParticipantAddOn.class)
                .displayName("Participant AddOn")
                .entityId(String.valueOf(returnAddon.getNetworkParticipantId()))
                .attributeName(returnAddon.getAddOnType())
                .newValue(returnAddon.getStatus())
                .previousValue(existingAddOn.getStatus())
                .createdById(inttraPrincipal.getId())
                .createdByName(inttraPrincipal.getName())
                .createdDate(new Date())
                .previousEntity(existingAddOn)
                .additionalInfo(ParticipantAddOnUtils.attributesToMap(returnAddon.getAttributes()))
                .build();
        auditTrailService.addAuditTrail(participantAddOnAuditTrail);

        return returnAddon;
    }

    // Methods for ParticipantAddOnTypeAttributes
    public List<ParticipantAddOnTypeAttribute> getAddOnTypeAttributes(String addOnType) {
        if (StringUtils.isBlank(addOnType)) {
            throw new WebApplicationException("addOnType is required", Response.Status.BAD_REQUEST);
        }
        
        ParticipantAddOnType participantAddOnType = participantAddOnsDao.getByAddOnType(addOnType.trim());
        if (participantAddOnType == null) {
            throw new WebApplicationException("Invalid addOnType", Response.Status.BAD_REQUEST);
        }
        
        List<ParticipantAddOnTypeAttribute> attributes = participantAddOnsDao.findAddOnTypeAttributesByAddOnType(addOnType.trim());
        return attributes != null ? attributes : List.of();
    }

    @Transactional
    public ParticipantAddOnTypeAttribute addAddOnTypeAttribute(String addOnType, ParticipantAddOnTypeAttribute attribute, InttraPrincipal inttraPrincipal) {
        
        ParticipantAddOnType participantAddOnType = participantAddOnsDao.getByAddOnType(addOnType.trim());
        if (participantAddOnType == null) {
            throw new WebApplicationException("Invalid addOnType", Response.Status.BAD_REQUEST);
        }
        
        // Normalize attribute type to proper enum case
        if (ParticipantAddOnTypeAttributeType.isValid(attribute.getAddOnTypeAttribute())) {
            ParticipantAddOnTypeAttributeType attributeType = ParticipantAddOnTypeAttributeType.fromString(attribute.getAddOnTypeAttribute());
            if (attributeType != null) {
                attribute.setAddOnTypeAttribute(attributeType.getValue());
            }
        }
        
        // Trim StatusReason values
        if (ParticipantAddOnTypeAttributeType.STATUS_REASON.getValue().equalsIgnoreCase(attribute.getAddOnTypeAttribute())
                && attribute.getValue() != null) {
            attribute.setValue(attribute.getValue().trim());
        }
               
        // Check for duplicates
        List<ParticipantAddOnTypeAttribute> existingAttributes = participantAddOnsDao.findAddOnTypeAttributesByAddOnType(addOnType.trim());
        if (existingAttributes != null) {
            boolean duplicate = existingAttributes.stream()
                .anyMatch(attr -> attr.getAddOnTypeAttribute().equalsIgnoreCase(attribute.getAddOnTypeAttribute()) 
                    && attr.getValue().equalsIgnoreCase(attribute.getValue()));
            if (duplicate) {
                throw new WebApplicationException("Duplicate attribute type and value combination", Response.Status.BAD_REQUEST);
            }
        }

        if (ParticipantAddOnTypeAttributeType.STATUS_REASON.getValue().equalsIgnoreCase(attribute.getAddOnTypeAttribute())
                && attribute.getValue() != null
                && attribute.getValue().length() > STATUS_REASON_MAX_LENGTH) {
            throw new WebApplicationException(
                    ParticipantAddOnTypeAttributeType.STATUS_REASON.getValue() + " cannot exceed "
                            + STATUS_REASON_MAX_LENGTH + " characters",
                    Response.Status.BAD_REQUEST);
        }
        
        attribute.setAddOnTypeId(participantAddOnType.getId());
        attribute.setCreatedBy(inttraPrincipal.calcFullName());
        attribute.setCreatedDate(new Date());
        attribute.setLastModifiedBy(inttraPrincipal.calcFullName());
        attribute.setLastModifiedDate(new Date());
        
        participantAddOnsDao.insertParticipantAddOnTypeAttribute(attribute);
        return attribute;
    }

    @Transactional
    public void deleteAddOnTypeAttribute(String addOnType, Integer id, InttraPrincipal inttraPrincipal) {
        if (StringUtils.isBlank(addOnType)) {
            throw new WebApplicationException("addOnType is required", Response.Status.BAD_REQUEST);
        }
        
        ParticipantAddOnType participantAddOnType = participantAddOnsDao.getByAddOnType(addOnType.trim());
        if (participantAddOnType == null) {
            throw new WebApplicationException("Invalid addOnType", Response.Status.BAD_REQUEST);
        }
        
        ParticipantAddOnTypeAttribute attribute = participantAddOnsDao.findParticipantAddOnTypeAttributeById(id);
        if (attribute == null) {
            throw new WebApplicationException("addOnTypeAttribute not found", Response.Status.NOT_FOUND);
        }
        
        if (!attribute.getAddOnTypeId().equals(participantAddOnType.getId())) {
            throw new WebApplicationException("addOnTypeAttribute does not belong to the specified addOnType", Response.Status.BAD_REQUEST);
        }
        
        participantAddOnsDao.deleteParticipantAddOnTypeAttribute(id);
    }
}

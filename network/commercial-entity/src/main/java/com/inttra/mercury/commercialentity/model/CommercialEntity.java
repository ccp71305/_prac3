package com.inttra.mercury.commercialentity.model;

import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.inttra.mercury.audittrail.model.AuditTrail;
import com.inttra.mercury.audittrail.model.AuditTrail.AuditTrailBuilder;
import com.inttra.mercury.audittrail.model.CompareField;
import com.inttra.mercury.audittrail.model.Field;
import com.inttra.mercury.audittrail.service.ComparableObject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;

import lombok.Data;

@Data
public class CommercialEntity extends ComparableObject<CommercialEntity> {

    private Integer id;

    @CompareField(displayName = "Company Legal Name")
    private String companyLegalName;

    @CompareField(displayName = "Enterprise ID")
    private String enterpriseId;

    @CompareField(displayName = "Tax ID")
    private String taxId;

    @CompareField(displayName = "Status")
    private String status;

    @CompareField(displayName = "Additional Info")
    private String additionalInfo;

    private String createdBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date createdOn;

    private String updatedBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date updatedOn;

    private List<CommercialEntityAddress> addresses;

    private List<CommercialEntityContact> contacts;

    private List<NetworkParticipant> networkParticipants;

    private List<CommercialEntityContract> contracts;

    @Override
    @JsonIgnore
    public List<AuditTrail> getAuditTrailsOnUpdate(InttraPrincipal inttraPrincipal, CommercialEntity objectToCompare) {
        return getAuditTrails(inttraPrincipal, this, objectToCompare);
    }

    @Override
    @JsonIgnore
    public List<AuditTrail> getAuditTrailsOnCreation(InttraPrincipal inttraPrincipal) {
        return getAuditTrails(inttraPrincipal, null, this);
    }

    @Override
    @JsonIgnore
    public List<AuditTrail> getAuditTrailsOnDeletion(InttraPrincipal inttraPrincipal) {
        return getAuditTrails(inttraPrincipal, this, null);
    }

    @JsonIgnore
    private List<AuditTrail> getAuditTrails(InttraPrincipal inttraPrincipal,
            CommercialEntity previousObject,
            CommercialEntity newObject) {
        List<Field> diffList = compare(previousObject, newObject, CommercialEntity.class);
        appendCollectionDiff(diffList,
            normalizeAddresses(previousObject),
            normalizeAddresses(newObject),
            "addresses",
            "Addresses");
        appendCollectionDiff(diffList,
            normalizeContacts(previousObject),
            normalizeContacts(newObject),
            "contacts",
            "Contacts");
        appendCollectionDiff(diffList,
            normalizeNetworkParticipants(previousObject),
            normalizeNetworkParticipants(newObject),
            "networkParticipants",
            "Network Participants");
        appendCollectionDiff(diffList,
            normalizeContracts(previousObject),
            normalizeContracts(newObject),
            "contracts",
            "Contracts");

        String entityId = String.valueOf(previousObject != null ? previousObject.getId() : newObject.getId());

        return diffList.stream()
                .filter(Objects::nonNull)
                .map(field -> buildAuditTrail(field, entityId, inttraPrincipal, previousObject))
                .collect(Collectors.toList());
    }

    private void appendCollectionDiff(List<Field> diffList,
            String previousValue,
            String newValue,
            String fieldName,
            String displayName) {
        Optional<Field> fieldDiff = compareField(previousValue, newValue, fieldName, displayName);
        fieldDiff.ifPresent(diffList::add);
    }

    private AuditTrail buildAuditTrail(Field field, String entityId, InttraPrincipal inttraPrincipal, CommercialEntity previousObject) {
        AuditTrailBuilder builder = AuditTrail.builder()
                .type(CommercialEntity.class)
                .displayName("Commercial Entity")
                .entityId(entityId)
                .attributeName(field.getDisplayName())
                .previousValue(field.getPreviousValue())
                .newValue(field.getNewValue())
                .createdById(String.valueOf(inttraPrincipal.getId()))
                .createdByName(inttraPrincipal.getName())
                .createdDate(new Date());
        
        if (previousObject != null) {
            builder.previousEntity(previousObject);
        }else{
            builder.previousEntity(new CommercialEntity());
        }
        
        return builder.build();
    }

    private String normalizeAddresses(CommercialEntity entity) {
        if (entity == null || entity.getAddresses() == null) {
            return null;
        }

        return entity.getAddresses().stream()
                .filter(Objects::nonNull)
                .map(address -> String.join("|",
                        String.valueOf(address.getAddressType()),
                        String.valueOf(address.getStreet()),
                        String.valueOf(address.getCity()),
                        String.valueOf(address.getStateProvinceSubdivision()),
                        String.valueOf(address.getPostalCode()),
                        String.valueOf(address.getCountry()),
                        String.valueOf(address.getIsPrimary())))
                .sorted()
                .collect(Collectors.joining(", "));
    }

    private String normalizeContacts(CommercialEntity entity) {
        if (entity == null || entity.getContacts() == null) {
            return null;
        }

        return entity.getContacts().stream()
                .filter(Objects::nonNull)
                .map(contact -> String.join("|",
                        String.valueOf(contact.getContactType()),
                        String.valueOf(contact.getContactName()),
                        String.valueOf(contact.getContactEmail()),
                        String.valueOf(contact.getIsPrimary())))
                .sorted()
                .collect(Collectors.joining(", "));
    }

    private String normalizeNetworkParticipants(CommercialEntity entity) {
        if (entity == null || entity.getNetworkParticipants() == null) {
            return null;
        }

        return entity.getNetworkParticipants().stream()
                .filter(Objects::nonNull)
                .map(networkParticipant -> String.join("|",
                        String.valueOf(networkParticipant.getId()),
                        String.valueOf(networkParticipant.getInttraCompanyId()),
                        String.valueOf(networkParticipant.getName())))
                .sorted()
                .collect(Collectors.joining(", "));
    }

    private String normalizeContracts(CommercialEntity entity) {
        if (entity == null || entity.getContracts() == null) {
            return null;
        }

        return entity.getContracts().stream()
                .filter(Objects::nonNull)
                .map(contract -> String.join("|",
                        String.valueOf(contract.getContractNumber()),
                        String.valueOf(contract.getContractName()),
                        String.valueOf(contract.getContractStatus()),
                        String.valueOf(contract.getStartDate()),
                        String.valueOf(contract.getEndDate())))
                .sorted()
                .collect(Collectors.joining(", "));
    }
}

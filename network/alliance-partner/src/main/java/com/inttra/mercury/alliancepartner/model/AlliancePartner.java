package com.inttra.mercury.alliancepartner.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.audittrail.model.AuditTrail;
import com.inttra.mercury.audittrail.model.CompareField;
import com.inttra.mercury.audittrail.model.Field;
import com.inttra.mercury.audittrail.service.ComparableObject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Data
@EqualsAndHashCode(callSuper = false)
@JsonIgnoreProperties(ignoreUnknown = true)
public class AlliancePartner extends ComparableObject<AlliancePartner> {

    private static final String FIELD_SEPARATOR = "|";
    private static final String COLLECTION_SEPARATOR = ", ";
    private static final Set<String> NETWORK_PARTICIPANT_SUMMARY_FIELDS = Set.of("id", "inttraCompanyId", "name");
    private static final Set<String> AUDIT_FIELDS_TO_EXCLUDE = Set.of("createdOn", "updatedOn", "createdBy", "updatedBy");

    private Integer id;
    private String alliancePartnerName;

    @CompareField(displayName = "Alliance Partner Type")
    private String alliancePartnerType;
    private NetworkParticipant networkParticipant;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date createdOn;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date updatedOn;

    private String createdBy;
    private String updatedBy;

    private List<NetworkParticipant> associatedNetworkParticipants;

    @Override
    @JsonIgnore
    public List<AuditTrail> getAuditTrailsOnUpdate(InttraPrincipal inttraPrincipal, AlliancePartner objectToCompare) {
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
            AlliancePartner previousObject,
            AlliancePartner newObject) {
        List<Field> diffList = compare(previousObject, newObject, AlliancePartner.class)
                .stream()
            .filter(field -> !AUDIT_FIELDS_TO_EXCLUDE.contains(field.getName()))
                .collect(Collectors.toList());

        appendCollectionDiff(diffList,
                normalizeNetworkParticipant(previousObject),
                normalizeNetworkParticipant(newObject),
                "networkParticipant",
                "Network Participant");
        appendCollectionDiff(diffList,
                normalizeAssociatedNetworkParticipants(previousObject),
                normalizeAssociatedNetworkParticipants(newObject),
                "associatedNetworkParticipants",
                "Associated Network Participants");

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

    private AuditTrail buildAuditTrail(Field field,
            String entityId,
            InttraPrincipal inttraPrincipal,
            AlliancePartner previousObject) {
        AuditTrail.AuditTrailBuilder builder = AuditTrail.builder()
                .type(AlliancePartner.class)
                .displayName("Alliance Partner")
                .entityId(entityId)
                .attributeName(field.getDisplayName())
                .previousValue(field.getPreviousValue())
                .newValue(field.getNewValue())
                .createdById(String.valueOf(inttraPrincipal.getId()))
                .createdByName(inttraPrincipal.getName())
                .createdDate(new Date());

        if (previousObject != null) {
            builder.previousEntity(previousObject);
        } else {
            builder.previousEntity(new AlliancePartner());
        }

        return builder.build();
    }

    private String normalizeNetworkParticipant(AlliancePartner partner) {
        if (partner == null || partner.getNetworkParticipant() == null) {
            return null;
        }
        return summarizeNetworkParticipant(partner.getNetworkParticipant());
    }

    private String normalizeAssociatedNetworkParticipants(AlliancePartner partner) {
        if (partner == null || partner.getAssociatedNetworkParticipants() == null) {
            return null;
        }

        return partner.getAssociatedNetworkParticipants().stream()
                .filter(Objects::nonNull)
                .map(this::summarizeNetworkParticipant)
                .sorted()
                .collect(Collectors.joining(COLLECTION_SEPARATOR));
    }

    private String summarizeNetworkParticipant(NetworkParticipant networkParticipant) {
        if (networkParticipant == null) {
            return null;
        }
        return summarizeByClassFields(networkParticipant, null, NETWORK_PARTICIPANT_SUMMARY_FIELDS);
    }

    private String summarizeByClassFields(Object object, Set<String> excludedFields, Set<String> includedFields) {
        java.lang.reflect.Field[] fields = object.getClass().getDeclaredFields();
        List<String> values = new ArrayList<>();

        for (java.lang.reflect.Field classField : fields) {
            if (Modifier.isStatic(classField.getModifiers())) {
                continue;
            }

            String fieldName = classField.getName();
            if (excludedFields != null && excludedFields.contains(fieldName)) {
                continue;
            }
            if (includedFields != null && !includedFields.contains(fieldName)) {
                continue;
            }

            classField.setAccessible(true);
            try {
                values.add(labeledValue(fieldName, classField.get(object)));
            } catch (IllegalAccessException e) {
                throw new IllegalStateException("Unable to summarize field: " + fieldName, e);
            }
        }

        return String.join(FIELD_SEPARATOR, values);
    }

    private String labeledValue(String fieldName, Object value) {
        return fieldName + "=" + String.valueOf(value);
    }
}

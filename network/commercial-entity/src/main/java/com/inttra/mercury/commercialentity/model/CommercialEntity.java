package com.inttra.mercury.commercialentity.model;

import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.lang.reflect.Modifier;
import java.util.stream.Collectors;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.audittrail.model.AuditTrail;
import com.inttra.mercury.audittrail.model.AuditTrail.AuditTrailBuilder;
import com.inttra.mercury.audittrail.model.CompareField;
import com.inttra.mercury.audittrail.model.Field;
import com.inttra.mercury.audittrail.service.ComparableObject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;

import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class CommercialEntity extends ComparableObject<CommercialEntity> {

    private static final Set<String> AUDIT_FIELDS = Set.of("id", "createdBy", "createdOn", "updatedBy", "updatedOn");
    private static final Set<String> NETWORK_PARTICIPANT_TRACKED_FIELDS = Set.of("inttraCompanyId", "name");
    private static final Set<String> NETWORK_PARTICIPANT_SUMMARY_FIELDS = Set.of("id", "inttraCompanyId", "name");

    private Integer id;

    @CompareField(displayName = "Company Legal Name")
    private String companyLegalName;

    @CompareField(displayName = "Enterprise Code")
    private String enterpriseCode;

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
        if (previousObject != null && newObject != null) {
            appendAddressFieldDiffs(diffList, previousObject, newObject);
            appendContactFieldDiffs(diffList, previousObject, newObject);
            appendNetworkParticipantFieldDiffs(diffList, previousObject, newObject);
            appendContractFieldDiffs(diffList, previousObject, newObject);
        } else {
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
        }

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

    private void appendAddressFieldDiffs(List<Field> diffList, CommercialEntity previousObject, CommercialEntity newObject) {
        Map<String, CommercialEntityAddress> previousAddresses = indexAddresses(previousObject);
        Map<String, CommercialEntityAddress> newAddresses = indexAddresses(newObject);

        for (String key : unionKeys(previousAddresses, newAddresses)) {
            CommercialEntityAddress previousAddress = previousAddresses.get(key);
            CommercialEntityAddress newAddress = newAddresses.get(key);

            if (previousAddress == null || newAddress == null) {
                appendCollectionDiff(diffList, summarizeAddress(previousAddress), summarizeAddress(newAddress), "addresses", "Addresses");
                continue;
            }

            appendReflectiveFieldDiffs(diffList, previousAddress, newAddress, "Addresses", AUDIT_FIELDS, null);
        }
    }

    private void appendContactFieldDiffs(List<Field> diffList, CommercialEntity previousObject, CommercialEntity newObject) {
        Map<String, CommercialEntityContact> previousContacts = indexContacts(previousObject);
        Map<String, CommercialEntityContact> newContacts = indexContacts(newObject);

        for (String key : unionKeys(previousContacts, newContacts)) {
            CommercialEntityContact previousContact = previousContacts.get(key);
            CommercialEntityContact newContact = newContacts.get(key);

            if (previousContact == null || newContact == null) {
                appendCollectionDiff(diffList, summarizeContact(previousContact), summarizeContact(newContact), "contacts", "Contacts");
                continue;
            }

            appendReflectiveFieldDiffs(diffList, previousContact, newContact, "Contacts", AUDIT_FIELDS, null);
        }
    }

    private void appendLabeledFieldDiff(List<Field> diffList,
            Object previousValue,
            Object newValue,
            String fieldName,
            String collectionName,
            String fieldLabel) {
        compareField(previousValue, newValue, fieldName, collectionName)
                .ifPresent(field -> {
                    field.setPreviousValue(withFieldLabel(fieldLabel, field.getPreviousValue()));
                    field.setNewValue(withFieldLabel(fieldLabel, field.getNewValue()));
                    diffList.add(field);
                });
    }

    private void appendNetworkParticipantFieldDiffs(List<Field> diffList, CommercialEntity previousObject, CommercialEntity newObject) {
        Map<String, NetworkParticipant> previousParticipants = indexNetworkParticipants(previousObject);
        Map<String, NetworkParticipant> newParticipants = indexNetworkParticipants(newObject);

        for (String key : unionKeys(previousParticipants, newParticipants)) {
            NetworkParticipant previousParticipant = previousParticipants.get(key);
            NetworkParticipant newParticipant = newParticipants.get(key);

            if (previousParticipant == null || newParticipant == null) {
                appendCollectionDiff(diffList, summarizeNetworkParticipant(previousParticipant), summarizeNetworkParticipant(newParticipant), "networkParticipants", "Network Participants");
                continue;
            }

            appendReflectiveFieldDiffs(diffList,
                    previousParticipant,
                    newParticipant,
                    "Network Participants",
                    null,
                    NETWORK_PARTICIPANT_TRACKED_FIELDS);
        }
    }

    private void appendContractFieldDiffs(List<Field> diffList, CommercialEntity previousObject, CommercialEntity newObject) {
        Map<String, CommercialEntityContract> previousContracts = indexContracts(previousObject);
        Map<String, CommercialEntityContract> newContracts = indexContracts(newObject);

        for (String key : unionKeys(previousContracts, newContracts)) {
            CommercialEntityContract previousContract = previousContracts.get(key);
            CommercialEntityContract newContract = newContracts.get(key);

            if (previousContract == null || newContract == null) {
                appendCollectionDiff(diffList, summarizeContract(previousContract), summarizeContract(newContract), "contracts", "Contracts");
                continue;
            }

            appendReflectiveFieldDiffs(diffList, previousContract, newContract, "Contracts", AUDIT_FIELDS, null);
        }
    }

    private <T> void appendReflectiveFieldDiffs(List<Field> diffList,
            T previousObject,
            T newObject,
            String collectionName,
            Set<String> excludedFields,
            Set<String> includedFields) {
        if (previousObject == null || newObject == null) {
            return;
        }

        java.lang.reflect.Field[] fields = previousObject.getClass().getDeclaredFields();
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
                Object previousValue = classField.get(previousObject);
                Object newValue = classField.get(newObject);
                appendLabeledFieldDiff(diffList,
                        previousValue,
                        newValue,
                        fieldName,
                        collectionName,
                        toDisplayLabel(fieldName));
            } catch (IllegalAccessException e) {
                throw new IllegalStateException("Unable to compare field: " + fieldName, e);
            }
        }
    }

    private Map<String, CommercialEntityAddress> indexAddresses(CommercialEntity entity) {
        return indexCollection(entity != null ? entity.getAddresses() : null, address -> addressKey(address));
    }

    private Map<String, CommercialEntityContact> indexContacts(CommercialEntity entity) {
        return indexCollection(entity != null ? entity.getContacts() : null, contact -> contactKey(contact));
    }

    private Map<String, NetworkParticipant> indexNetworkParticipants(CommercialEntity entity) {
        return indexCollection(entity != null ? entity.getNetworkParticipants() : null, participant -> networkParticipantKey(participant));
    }

    private Map<String, CommercialEntityContract> indexContracts(CommercialEntity entity) {
        return indexCollection(entity != null ? entity.getContracts() : null, contract -> contractKey(contract));
    }

    private <T> Map<String, T> indexCollection(List<T> items, java.util.function.Function<T, String> keyBuilder) {
        Map<String, T> indexedItems = new LinkedHashMap<>();
        if (items == null) {
            return indexedItems;
        }

        for (T item : items) {
            if (item != null) {
                indexedItems.put(keyBuilder.apply(item), item);
            }
        }
        return indexedItems;
    }

    private <T> List<String> unionKeys(Map<String, T> previousItems, Map<String, T> newItems) {
        LinkedHashMap<String, Boolean> keys = new LinkedHashMap<>();
        previousItems.keySet().forEach(key -> keys.put(key, Boolean.TRUE));
        newItems.keySet().forEach(key -> keys.put(key, Boolean.TRUE));
        return keys.keySet().stream().sorted().collect(Collectors.toList());
    }

    private String addressKey(CommercialEntityAddress address) {
        return address.getId() != null ? "id=" + address.getId() : summarizeAddress(address);
    }

    private String contactKey(CommercialEntityContact contact) {
        return contact.getId() != null ? "id=" + contact.getId() : summarizeContact(contact);
    }

    private String networkParticipantKey(NetworkParticipant participant) {
        return participant.getId() > 0 ? "id=" + participant.getId() : summarizeNetworkParticipant(participant);
    }

    private String contractKey(CommercialEntityContract contract) {
        return contract.getId() != null ? "id=" + contract.getId() : summarizeContract(contract);
    }

    private String summarizeAddress(CommercialEntityAddress address) {
        if (address == null) {
            return null;
        }
        return summarizeByClassFields(address, AUDIT_FIELDS, null);
    }

    private String summarizeContact(CommercialEntityContact contact) {
        if (contact == null) {
            return null;
        }
        return summarizeByClassFields(contact, AUDIT_FIELDS, null);
    }

    private String summarizeNetworkParticipant(NetworkParticipant networkParticipant) {
        if (networkParticipant == null) {
            return null;
        }
        return summarizeByClassFields(networkParticipant, null, NETWORK_PARTICIPANT_SUMMARY_FIELDS);
    }

    private String summarizeContract(CommercialEntityContract contract) {
        if (contract == null) {
            return null;
        }
        return summarizeByClassFields(contract, AUDIT_FIELDS, null);
    }

    private String summarizeByClassFields(Object object, Set<String> excludedFields, Set<String> includedFields) {
        java.lang.reflect.Field[] fields = object.getClass().getDeclaredFields();
        List<String> values = new java.util.ArrayList<>();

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

        return String.join("|", values);
    }

    private String normalizeAddresses(CommercialEntity entity) {
        if (entity == null || entity.getAddresses() == null) {
            return null;
        }

        return entity.getAddresses().stream()
                .filter(Objects::nonNull)
                .map(this::summarizeAddress)
                .sorted()
                .collect(Collectors.joining(", "));
    }

    private String normalizeContacts(CommercialEntity entity) {
        if (entity == null || entity.getContacts() == null) {
            return null;
        }

        return entity.getContacts().stream()
                .filter(Objects::nonNull)
            .map(this::summarizeContact)
                .sorted()
                .collect(Collectors.joining(", "));
    }

    private String normalizeNetworkParticipants(CommercialEntity entity) {
        if (entity == null || entity.getNetworkParticipants() == null) {
            return null;
        }

        return entity.getNetworkParticipants().stream()
                .filter(Objects::nonNull)
            .map(this::summarizeNetworkParticipant)
                .sorted()
                .collect(Collectors.joining(", "));
    }

    private String normalizeContracts(CommercialEntity entity) {
        if (entity == null || entity.getContracts() == null) {
            return null;
        }

        return entity.getContracts().stream()
                .filter(Objects::nonNull)
            .map(this::summarizeContract)
                .sorted()
                .collect(Collectors.joining(", "));
    }

    private String labeledValue(String fieldName, Object value) {
        return fieldName + "=" + String.valueOf(value);
    }

    private String withFieldLabel(String fieldLabel, String value) {
        if (value == null) {
            return null;
        }
        return fieldLabel + ": " + value;
    }

    private String toDisplayLabel(String fieldName) {
        return fieldName;
    }
}

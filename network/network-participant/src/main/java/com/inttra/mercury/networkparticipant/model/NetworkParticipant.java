package com.inttra.mercury.networkparticipant.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.google.common.base.Strings;
import com.inttra.mercury.audittrail.model.AuditTrail;
import com.inttra.mercury.audittrail.model.CompareField;
import com.inttra.mercury.audittrail.model.Field;
import com.inttra.mercury.audittrail.service.ComparableObject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.model.Identifier;
import com.inttra.mercury.util.CollectionSupport;
import com.inttra.mercury.util.CommonConstants;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class NetworkParticipant extends ComparableObject<NetworkParticipant> {

    private int id;

    @Size(max = 35)
    @CompareField(displayName = "Global ID")
    private String globalId;

    @Size(min = 1, max = 80, message = "Company name size must be between 1 and 80")
    @CompareField(displayName = "Name")
    private String name;

    @Size(max = 35)
    @CompareField(displayName = "Name 1")
    private String name1;

    @Size(max = 35)
    @CompareField(displayName = "Name 2")
    private String name2;

    private boolean registered;

    @CompareField(displayName = "Is HeadQuarter")
    private boolean headquarter;

    @CompareField(displayName = "Global Parent Id")
    private Integer globalParentId;

    @CompareField(displayName = "Address")
    private List<Address> address;

    @CompareField(displayName = "Identifiers")
    private List<Identifier<NetworkParticipantIdentifierType>> identifier;

    @CompareField(displayName = "Network Function")
    private List<NetworkFunction> networkFunction;

    @CompareField(displayName = "Contact")
    private Contact contact;

    @CompareField(displayName = "Modules")
    private List<ParticipantModule> moduleStatus;

    @Size(max = 35)
    @CompareField(displayName = "Status")
    private String status;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date createdDateUtc;

    @Size(max = 35)
    private String createdBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date lastModifiedDateUtc;

    @Size(max = 35)
    private String lastModifiedBy;

    @CompareField(displayName = "INTTRA CompanyID")
    private Integer inttraCompanyId;

    public String getScacCode() {
        if (identifier != null) {
            return identifier.stream()
                    .filter(id -> id.getType().equals(NetworkParticipantIdentifierType.scacCode))
                    .findFirst()
                    .map(Identifier::getValue)
                    .orElse(null);
        }
        return null;
    }

    @JsonIgnore
    public boolean hasVesselOperatingCarrierFunction() {
        return CollectionSupport.collectionHas(CollectionSupport.allOrEmptyList(networkFunction, NetworkFunction::getFunctionCode), NetworkFunctionCodeType.Carrier_VO);
    }

    @JsonIgnore
    public boolean hasNonVesselOperatingCarrierFunction() {
        return CollectionSupport.collectionHas(CollectionSupport.allOrEmptyList(networkFunction, NetworkFunction::getFunctionCode), NetworkFunctionCodeType.Carrier_NVO);
    }

    @JsonIgnore
    public boolean hasCarrierFunctions() {
        return CollectionSupport.allOrEmptyList(networkFunction, NetworkFunction::getFunctionCode).stream()
                .filter(Objects::nonNull)
                .anyMatch(functionCode -> NetworkFunctionCodeType.isCarrierFunctionCode(functionCode));
    }

    @JsonIgnore
    public boolean hasCustomerFunctions() {
        return CollectionSupport.allOrEmptyList(networkFunction, NetworkFunction::getFunctionCode).stream()
                .filter(Objects::nonNull)
                .anyMatch(functionCode -> NetworkFunctionCodeType.isCustomerFunctionCode(functionCode));
    }

    @JsonIgnore
    public boolean isINTTRA() {
        return CommonConstants.INTTRA_COMPANY_ID_INTEGER.equals(this.inttraCompanyId);
    }

    @JsonIgnore
    public String getCustomerPrimaryCountry() {
        if(this.address != null && !this.address.isEmpty()) {
            return this.address.get(0).getCountry();
        }
        return null;
    }

    @JsonIgnore
    public boolean hasSameName(NetworkParticipant networkParticipantToCompare) {
        if(networkParticipantToCompare == null) {
            return false;
        }

        return compareField(this.name, networkParticipantToCompare.name) &&
                compareField(this.name1, networkParticipantToCompare.name1) &&
                compareField(this.name2, networkParticipantToCompare.name2);
    }

    @JsonIgnore
    public boolean hasSameContact(Contact contactToCompare) {
        if(contactToCompare == null) {
            return false;
        }
        return compareField(this.contact.firstName, contactToCompare.firstName) &&
                compareField(this.contact.surname, contactToCompare.surname) &&
                compareField(this.contact.emailAddress, contactToCompare.emailAddress)&&
                compareField(this.contact.primaryPhone,contactToCompare.primaryPhone)&&
                compareField(this.contact.fax,contactToCompare.fax);
    }

    @JsonIgnore
    public boolean hasSameAddress(NetworkParticipant networkParticipantToCompare) {
        if(networkParticipantToCompare == null) {
            return false;
        }

        return compareField(this.getPrimaryAddress(), networkParticipantToCompare.getPrimaryAddress());
    }

    @JsonIgnore
    public Address getPrimaryAddress() {
        if(this.address != null && !this.address.isEmpty()) {
            return this.address.get(0);
        }
        return null;
    }

    @Override
    @JsonIgnore
    public List<AuditTrail> getAuditTrailsOnUpdate(InttraPrincipal inttraPrincipal, NetworkParticipant objectToCompare) throws IllegalAccessException {
        return getAuditTrails(inttraPrincipal, this, objectToCompare);
    }

    @Override
    @JsonIgnore
    public List<AuditTrail> getAuditTrailsOnCreation(InttraPrincipal inttraPrincipal) throws IllegalAccessException {
        return getAuditTrails(inttraPrincipal, null, this);
    }

    @Override
    @JsonIgnore
    public List<AuditTrail> getAuditTrailsOnDeletion(InttraPrincipal inttraPrincipal) throws IllegalAccessException {
        return getAuditTrails(inttraPrincipal, this, null);
    }

    @JsonIgnore
    private List<AuditTrail> getAuditTrails(InttraPrincipal inttraPrincipal,
                                                                NetworkParticipant previousObject,
                                                                NetworkParticipant newObject) throws IllegalAccessException {
        List<Field> diffList = compare(previousObject, newObject, NetworkParticipant.class);
        String entityId = String.valueOf(previousObject != null ? previousObject.getId() : newObject.getId());
        return diffList.stream().filter(Objects::nonNull)
                .map(field -> {
                    AuditTrail auditTrail = AuditTrail.builder()
                            .type(NetworkParticipant.class)
                            .displayName("Network Participant")
                            .entityId(entityId)
                            .attributeName(field.getDisplayName())
                            .previousValue(field.getPreviousValue())
                            .newValue(field.getNewValue())
                            .createdById(String.valueOf(inttraPrincipal.getId()))
                            .createdByName(inttraPrincipal.getName())
                            .createdDate(new Date())
                            .previousEntity(previousObject)
                            .build();
                    return auditTrail;
                })
                .collect(Collectors.toList());
    }
}

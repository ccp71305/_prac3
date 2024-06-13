package com.inttra.mercury.networkparticipant.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.inttra.mercury.audittrail.model.AuditTrail;
import com.inttra.mercury.audittrail.model.CompareField;
import com.inttra.mercury.audittrail.model.Field;
import com.inttra.mercury.audittrail.service.ComparableObject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class ParticipantHierarchy extends ComparableObject<ParticipantHierarchy> {

    @JsonIgnore
    Integer parentNetworkParticipantId;

    @CompareField(displayName = "Parent InttraCompany Id")
    Integer parentInttraCompanyId;

    @CompareField(displayName = "Child InttraCompany ID")
    Integer childInttraCompanyId;

    @JsonIgnore
    Integer childNetworkParticipantId;

    @CompareField(displayName = "Company Level")
    Integer companyLevel;

    @Override
    public String toString() {
        return String.format("Parent InttraCompanyId: %s, Child InttraCompanyId: %s, CompanyLevel: %s", this.parentInttraCompanyId, this.childInttraCompanyId, this.companyLevel.toString());

    }

    @Override
    public List<AuditTrail> getAuditTrailsOnUpdate(InttraPrincipal inttraPrincipal, ParticipantHierarchy objectToCompare) throws IllegalArgumentException {
        return getAuditTrails(inttraPrincipal, this, objectToCompare);
    }

    @Override
    public List<AuditTrail> getAuditTrailsOnCreation(InttraPrincipal inttraPrincipal) throws IllegalArgumentException {
        return getAuditTrails(inttraPrincipal, null, this);
    }

    @Override
    public List<AuditTrail> getAuditTrailsOnDeletion(InttraPrincipal inttraPrincipal) throws IllegalArgumentException {
        return getAuditTrails(inttraPrincipal, this, null);
    }

    @JsonIgnore
    public List<AuditTrail> getAuditTrails(InttraPrincipal inttraPrincipal, ParticipantHierarchy previousObject, ParticipantHierarchy newObject) {
        List<Field> diffList = compare(previousObject, newObject, ParticipantHierarchy.class);
        String entityId = String.valueOf(previousObject != null ? previousObject.getChildNetworkParticipantId(): newObject.getChildNetworkParticipantId());
        return diffList.stream().filter(Objects::nonNull)
                .map(field -> {
                    AuditTrail auditTrail = AuditTrail.builder()
                            .type(ParticipantHierarchy.class)
                            .displayName("Participant Hierarchy")
                            .entityId(entityId)
                            .attributeName("Participant Hierarchy")
                            .previousValue(previousObject == null ? "" : previousObject.toString())
                            .newValue(newObject == null ? "" : newObject.toString())
                            .createdById(String.valueOf(inttraPrincipal.getId()))
                            .createdByName(inttraPrincipal.getName())
                            .createdDate(new Date())
                            .previousEntity(previousObject == null ? new ParticipantHierarchy() : previousObject)
                            .build();
                    return auditTrail;
                })
                .collect(Collectors.toList());
    }


}

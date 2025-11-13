package com.inttra.mercury.connections.model.connectionrules;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.connections.model.ObjectComparison;
import com.inttra.mercury.connections.persistence.model.mercury.Field;
import com.inttra.mercury.networkparticipant.model.NetworkParticipantAttribute;
import com.inttra.mercury.networkparticipant.model.NetworkParticipantAttributeType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbIgnore;

import jakarta.validation.constraints.Min;
import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class ParticipantConnectionRulesStatus extends ObjectComparison<ParticipantConnectionRulesStatus> {

    @Min(value = 1)
    private int networkParticipantId;

    private boolean status;

    private boolean statusDefined;

    private String auditTrailId;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date createdDate;

    private String createdBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date lastModifiedDate;

    private String lastModifiedBy;

    @JsonIgnore
    private int participantAttributeId;


    @JsonIgnore
    public void setAudit(InttraPrincipal inttraPrincipal) {
        if(createdDate == null) {
            createdDate = Date.from(Instant.now(Clock.systemUTC()));
            createdBy = inttraPrincipal.calcFullName();
        }

        lastModifiedDate = Date.from(Instant.now(Clock.systemUTC())); // Always Override
        lastModifiedBy = inttraPrincipal.calcFullName();
    }


    @Override
    public List<Field> getDifference(ParticipantConnectionRulesStatus objectToCompare) {
        List<Field> diffFields = new ArrayList<>();
        if(objectToCompare != null) {
            compareField(this.status, objectToCompare.isStatus(), "status", "Status")
                    .ifPresent(field -> diffFields.add(field));
            compareField(this.statusDefined, objectToCompare.isStatusDefined(), "statusDefined", "Status Defined")
                    .ifPresent(field -> diffFields.add(field));
        }
        return diffFields.stream().filter(Objects::nonNull).collect(Collectors.toList());
    }

    @JsonIgnore
    @DynamoDbIgnore
    public static ParticipantConnectionRulesStatusBuilder builderFromAttributes(NetworkParticipantAttribute statusAttribute, NetworkParticipantAttribute statusAuditIdAttribute) {
        if(statusAttribute == null || !NetworkParticipantAttributeType.EnableConnectionRules.getDbKey().equalsIgnoreCase(statusAttribute.getName())) {
            throw new IllegalArgumentException("Invalid Attributes ");
        }
        return ParticipantConnectionRulesStatus.builder()
                .networkParticipantId(statusAttribute.getNetworkParticipantId())
                .status(Boolean.valueOf(statusAttribute.getValue()))
                .statusDefined(true)
                .auditTrailId(Optional.ofNullable(statusAuditIdAttribute).map(NetworkParticipantAttribute::getValue).orElse(null))
                .createdDate(statusAttribute.getCreatedDate())
                .createdBy(statusAttribute.getCreatedBy())
                .lastModifiedBy(statusAttribute.getLastModifiedBy())
                .lastModifiedDate(statusAttribute.getLastModifiedDate())
                .participantAttributeId(statusAttribute.getId());
    }

    @JsonIgnore
    @DynamoDbIgnore
    public static ParticipantConnectionRulesStatus getDefaultInstance(int networkParticipantId) {
        return ParticipantConnectionRulesStatus.builder()
                .networkParticipantId(networkParticipantId)
                .status(true) // Default value 'TRUE'
                .statusDefined(false)
                .build();
    }

    @JsonIgnore
    @DynamoDbIgnore
    public NetworkParticipantAttribute getNetworkParticipantAttribute() {
        return NetworkParticipantAttribute.builder()
                .id(this.participantAttributeId)
                .networkParticipantId(this.networkParticipantId)
                .name(NetworkParticipantAttributeType.EnableConnectionRules.getDbKey())
                .value(String.valueOf(this.status))
                .active(true)
                .createdDate(this.createdDate)
                .createdBy(this.createdBy)
                .lastModifiedDate(this.lastModifiedDate)
                .lastModifiedBy(this.lastModifiedBy)
                .build();
    }
}

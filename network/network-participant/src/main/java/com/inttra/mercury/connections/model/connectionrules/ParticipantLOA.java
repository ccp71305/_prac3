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
public class ParticipantLOA extends ObjectComparison<ParticipantLOA> {

    @Min(value = 1)
    private int networkParticipantId;

    private boolean loaRequired;

    private boolean loaRequirementsDefined;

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
    public List<Field> getDifference(ParticipantLOA objectToCompare) {
        List<Field> diffFields = new ArrayList<>();
        if(objectToCompare != null) {
            compareField(this.loaRequired, objectToCompare.isLoaRequired(), "loaRequired", "LOA Required").ifPresent(field -> diffFields.add(field));
            compareField(this.loaRequirementsDefined, objectToCompare.isLoaRequirementsDefined(), "loaRequiredDefined", "LOA Required Defined").ifPresent(field -> diffFields.add(field));
        }
        return diffFields.stream().filter(Objects::nonNull).collect(Collectors.toList());
    }

    @JsonIgnore
    @DynamoDbIgnore
    public static ParticipantLOABuilder builderFromAttributes(NetworkParticipantAttribute loaAttribute, NetworkParticipantAttribute loaAuditIdAttribute) {
        if(loaAttribute == null || !NetworkParticipantAttributeType.RequiresLOA.getDbKey().equalsIgnoreCase(loaAttribute.getName())) {
            throw new IllegalArgumentException("Invalid Attributes");
        }
        return ParticipantLOA.builder()
                .networkParticipantId(loaAttribute.getNetworkParticipantId())
                .loaRequired(Boolean.valueOf(loaAttribute.getValue()))
                .loaRequirementsDefined(true)
                .auditTrailId(Optional.ofNullable(loaAuditIdAttribute).map(NetworkParticipantAttribute::getValue).orElse(null))
                .createdDate(loaAttribute.getCreatedDate())
                .createdBy(loaAttribute.getCreatedBy())
                .lastModifiedBy(loaAttribute.getLastModifiedBy())
                .lastModifiedDate(loaAttribute.getLastModifiedDate())
                .participantAttributeId(loaAttribute.getId());

    }

    @JsonIgnore
    @DynamoDbIgnore
    public static ParticipantLOA getDefaultInstance(int networkParticipantId) {
        return ParticipantLOA.builder()
                .networkParticipantId(networkParticipantId)
                .loaRequired(false)
                .loaRequirementsDefined(false)
                .build();
    }

    @JsonIgnore
    @DynamoDbIgnore
    public NetworkParticipantAttribute getNetworkParticipantAttribute() {
        return NetworkParticipantAttribute.builder()
                .id(this.participantAttributeId)
                .networkParticipantId(this.networkParticipantId)
                .name(NetworkParticipantAttributeType.RequiresLOA.getDbKey())
                .value(String.valueOf(this.loaRequired))
                .active(true)
                .createdDate(this.createdDate)
                .createdBy(this.createdBy)
                .lastModifiedDate(this.lastModifiedDate)
                .lastModifiedBy(this.lastModifiedBy)
                .build();
    }
}

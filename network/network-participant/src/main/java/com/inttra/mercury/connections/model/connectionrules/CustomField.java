package com.inttra.mercury.connections.model.connectionrules;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.inttra.mercury.networkparticipant.model.NetworkParticipantAttribute;
import com.inttra.mercury.networkparticipant.model.NetworkParticipantAttributeType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.Length;

import jakarta.validation.constraints.NotBlank;
import java.util.Date;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class CustomField {

    private static final String CUSTOM_FIELD_VALUE_PATTERN = "%s|%s";

    private int id; // NetworkParticipantAttributeId;

    @NotBlank(message = "DisplayName cannot be empty")
    @Length(max = 128, message = "DisplayName can have maximum of 128 characters")
    private String displayName;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date createdDate;

    private String createdBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date lastModifiedDate;

    private String lastModifiedBy;

    @JsonIgnore
    public DataField buildDataField(String fieldName, int order) {
        return DataField.builder()
                .customFieldId(id)
                .fieldName(fieldName)
                .displayName(displayName)
                .fieldType(DataFieldType.Custom)
                .displayType(DisplayType.TEXT_BOX)
                .order(order)
                .build();
    }

    @JsonIgnore
    public NetworkParticipantAttribute buildParticipantAttribute(int networkParticipantId,  String numberedField) {
        return NetworkParticipantAttribute.builder()
                .networkParticipantId(networkParticipantId)
                .active(true)
                .name(NetworkParticipantAttributeType.CustomFieldForCarrierConnectionRule.getDbKey())
                .value(String.format(CUSTOM_FIELD_VALUE_PATTERN, numberedField, this.getDisplayName()))
                .id(id)
                .build();
    }
}

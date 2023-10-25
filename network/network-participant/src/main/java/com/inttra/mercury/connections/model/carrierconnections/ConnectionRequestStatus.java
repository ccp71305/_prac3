package com.inttra.mercury.connections.model.carrierconnections;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.connections.model.FieldIdentifier;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotNull;

@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class ConnectionRequestStatus extends FieldIdentifier<ConnectionRequestStatus> {

    @NotNull
    private ConnectionRequestStatusType type;
    private String displayValue;

    public String getDisplayValue() {
        if(type != null) {
            return type.getDisplayValue();
        }
        return displayValue;
    }

    @JsonIgnore
    public static ConnectionRequestStatusBuilder statusBuilder(ConnectionRequestStatusType type) {
        return new ConnectionRequestStatusBuilder().type(type).displayValue(type.getDisplayValue());
    }

    @Override
    protected String getFieldName() {
        return "statusType";
    }

    @Override
    protected String getDisplayName() {
        return "Status";
    }

    @Override
    protected boolean hasSameIdentifier(ConnectionRequestStatus fieldToCompare) {
        if (fieldToCompare != null && fieldToCompare.type != null) {
            return fieldToCompare.type == this.type;
        }
        return false;
    }

    @JsonIgnore
    public ConnectionRequestStatus(Integer legacyId) {
        // Constructor with legacy id
        if(legacyId != null) {
            this.type = ConnectionRequestStatusType.stream().filter(status -> legacyId.intValue() == status.getLegacyId())
                    .findFirst().orElse(ConnectionRequestStatusType.SUBMITTED); // default
        }
        else {
            this.type = ConnectionRequestStatusType.SUBMITTED; // default
        }
    }
}

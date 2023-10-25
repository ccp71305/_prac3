package com.inttra.mercury.connections.model.connectionrules;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.inttra.mercury.bean.UniqueKeyElements;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.util.Collections;
import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class ParticipantCustomFields {

    @Min(value = 1, message = "Invalid NetworkParticipantId")
    private int networkParticipantId;

    @NotNull
    @Valid
    @UniqueKeyElements(message = "Custom Fields has duplicate values (case-insensitive)")
    private CustomFields customFields;

    @JsonIgnore
    public List<DataField> getDefinedDataFieldList() {
        return this.customFields != null && this.customFields.hasFieldsDefined() ? this.customFields.getCustomDataFields(0) : Collections.emptyList();
    }

}

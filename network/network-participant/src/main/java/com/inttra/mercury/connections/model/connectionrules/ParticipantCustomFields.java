package com.inttra.mercury.connections.model.connectionrules;

import com.inttra.mercury.bean.UniqueKeyElements;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.Valid;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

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

}

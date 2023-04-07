package com.inttra.mercury.ebl.common.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.Positive;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class EBLProviderConfiguration {

    @Positive
    private int networkParticipantId;

    @NotEmpty
    private String attributeName;

    @NotEmpty
    private String attributeValue;

    private boolean multiValued;

}

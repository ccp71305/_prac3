package com.inttra.mercury.sefeed.dao;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class EquipmentDetails {
    private String equipmentSizeCodeValue;
    private String equipmentSizeDescription;
    private String fullIndicator;
    private String equipmentIdentifier;
}

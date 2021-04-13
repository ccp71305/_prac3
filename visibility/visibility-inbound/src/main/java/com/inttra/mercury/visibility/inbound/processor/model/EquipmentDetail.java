package com.inttra.mercury.visibility.inbound.processor.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class EquipmentDetail {
    private String equipmentClass;
    private String equipmentIdentifier;
    private Identifier equipmentTypeIdentifier;
    private String equipmentStatus;
}

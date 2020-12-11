package com.inttra.mercury.visibility.model.containerEvent;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel
public class EquipmentDetail {
    @ApiModelProperty(value = "The unique identifier for the equipment, which should follow the BIC ISO Container Identification Number where possible.", required = true)
    private String equipmentReference;

    @ApiModelProperty(value = "ISO Size Type Code associated with the equipment.")
    private String equipmentSizeTypeCode;

    @ApiModelProperty(value = "Code to denote whether the equipment is empty or laden.")
    private EmptyIndicatorCode emptyIndicatorCode;

    @ApiModelProperty(value = "List of unique seal numbers.")
    private Set<String> sealNumbers;

}

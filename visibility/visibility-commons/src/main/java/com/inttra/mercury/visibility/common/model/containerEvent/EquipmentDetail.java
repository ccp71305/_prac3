package com.inttra.mercury.visibility.common.model.containerEvent;

import com.inttra.mercury.visibility.common.model.constraints.StringCollectionPattern;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.Size;
import java.util.Set;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel
public class EquipmentDetail {
    @Size(max = 17)
    @ApiModelProperty(value = "The unique identifier for the equipment, which should follow the BIC ISO Container Identification Number where possible.", required = true)
    private String equipmentReference;

    @ApiModelProperty(value = "ISO Size Type Code associated with the equipment.", required = true)
    private String equipmentSizeTypeCode;

    @ApiModelProperty(value = "Code to denote whether the equipment is empty or laden.", required = true)
    private EmptyIndicatorCode emptyIndicatorCode;

    @StringCollectionPattern(max = 35, message="One or more Seal Numbers exceed max size")
    @ApiModelProperty(value = "List of unique seal numbers.")
    private Set<String> sealNumbers;

}

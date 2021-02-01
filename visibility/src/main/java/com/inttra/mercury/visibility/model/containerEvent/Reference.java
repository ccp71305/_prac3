package com.inttra.mercury.visibility.model.containerEvent;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel
public class Reference {
    @ApiModelProperty(value = "References type", allowableValues = "CarrierBookingReference, BillOfLadingNumber", required = true)
    private ReferenceType referenceType;

    @ApiModelProperty(value = "References value", required = true)
    private String referenceValue;
}

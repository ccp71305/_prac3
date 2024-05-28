package com.inttra.mercury.visibility.common.model.containerEvent;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.Size;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel
public class Reference {
    @ApiModelProperty(value = "References type", allowableValues = "CarrierBookingReference, BillOfLadingNumber", required = true)
    private ReferenceType referenceType;

    @Size(max = 35)
    @ApiModelProperty(value = "References value", required = true)
    private String referenceValue;

    @ApiModelProperty(value = "True - Do not send in outbound. False - Send in outbound", hidden = true)
    private boolean ignoreForOutbound;
}

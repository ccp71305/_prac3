package com.inttra.mercury.booking.model.INTTRACommon.Artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.inttra.mercury.booking.model.Common.Artifacts.Volume;
import com.inttra.mercury.booking.model.Common.Artifacts.Weight;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Size;

@Data
@NoArgsConstructor
@DynamoDBDocument
public class SplitGoodsDetails {
    public static final String ERROR_999990 = "999990";

    @Size(max = 17, message = ERROR_999990)
    @ApiModelProperty(required = true, value = "Container number.")
    private String equipmentIdentifier;

    @Max(99999999)
    @ApiModelProperty(value = "Number of items countable without disassembling packaging.")
    private Integer packageCount;

    @Valid
    private Weight grossWeight;

    @Valid
    private Volume grossVolume;
}

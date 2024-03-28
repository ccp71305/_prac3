package com.inttra.mercury.shippinginstruction.model.request.artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.inttra.mercury.shippinginstruction.model.INTTRACommon.Artifacts.Measurement;
import com.inttra.mercury.shippinginstruction.model.INTTRACommon.Types.VolumeUomType;
import com.inttra.mercury.shippinginstruction.model.INTTRACommon.Types.WeightUomType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.Valid;

@Data
@NoArgsConstructor
@DynamoDBDocument
@Builder
@AllArgsConstructor
public class SISplitGoods {
    private String containerNumber;
    private Integer packageCount;

    @Valid
    private Measurement<WeightUomType> grossWeight;

    @Valid
    private Measurement<VolumeUomType> grossVolume;

}

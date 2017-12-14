package com.inttra.mercury.booking.model.INTTRACommon.Artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.inttra.mercury.booking.model.Common.Types.VolumeType;
import com.inttra.mercury.booking.model.Common.Types.WeightType;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@DynamoDBDocument
public class SplitGoodsDetails {

    private String equipmentIdentifier;

    private Integer packageCount;

    private WeightType grossWeightType;

    private String grossWeightValue;

    private VolumeType grossVolumeType;

    private String grossVolumeValue;
}

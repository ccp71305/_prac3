package com.inttra.mercury.booking.model.INTTRACommon.Artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.inttra.mercury.booking.model.Common.Types.VolumeType;
import com.inttra.mercury.booking.model.Common.Types.WeightType;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@DynamoDBDocument
public class SplitHazardousGoodsDetails {

    private String equipmentIdentifier;

    private Integer packageCount;

    private WeightType netnetWeightType;

    private BigDecimal netnetWeightValue;

    private VolumeType netVolumeType;

    private BigDecimal netVolumeValue;
}

package com.inttra.mercury.shippinginstruction.model.request.artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;
import com.inttra.mercury.shippinginstruction.model.INTTRACommon.Artifacts.GoodsClassification;
import com.inttra.mercury.shippinginstruction.model.INTTRACommon.Artifacts.Measurement;
import com.inttra.mercury.shippinginstruction.model.INTTRACommon.Types.VolumeUomType;
import com.inttra.mercury.shippinginstruction.model.INTTRACommon.Types.WeightUomType;
import com.inttra.mercury.shippinginstruction.model.request.types.SIExportDeclarationType;
import com.inttra.mercury.shippinginstruction.model.request.types.SIPackageLevelType;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.Valid;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@DynamoDBDocument
@Builder
@AllArgsConstructor
public class SIGoodsDetail {

    @DynamoDBTypeConvertedEnum
    private SIPackageLevelType packageLevel;
    private Integer packageCount;
    private String packageTypeCode;
    private String packageTypeDescription;
    private List<String> goodsDescription;

    @Valid
    private List<GoodsClassification> classifications;

    @Valid
    private Measurement<WeightUomType> grossWeight;

    @Valid
    private Measurement<VolumeUomType> grossVolume;

    @Valid
    private List<SIReference> references;

    private List<String> marks = new ArrayList<>();

    @Valid
    private List<SISplitGoods> splitGoods;

    @Valid
    private List<SIHazardousGoodsDetail> hazardousDetails;

    @DynamoDBTypeConvertedEnum
    private SIExportDeclarationType exportDeclarationType;

    @Valid
    private SIHouseBillDetail houseBillDetail;

    @Valid
    @ApiModelProperty(value = "List of inner and inner-inner packaging")
    private List<SIGoodsDetail> nextlevelGoodsDetails;
}

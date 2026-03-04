package com.inttra.mercury.webbl.model;

import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import com.inttra.mercury.webbl.model.types.PackageType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@DynamoDbBean
@Builder
public class PackageDetails {
    private PackageType packageType;

    private Integer lineNumber;

    private Integer count;

    private String typeCode;

    private String typeValue;

    private String typeDescription;

    private Integer inCount;

    private String inTypeCode;

    private String inTypeValue;

    private String inTypeDescription;

    private Integer inInCount;

    private String inInTypeCode;

    private String inInTypeValue;

    private String inInTypeDescription;

    private String goodsDescription;

    private List<GoodsClassification> goodsClassifications;

    private Weight goodsGrossWeight;

    private Volume goodsGrossVolume;

    private List<GoodsReference> goodsReferences = new ArrayList<>();

    private List<String> marks = new ArrayList<>();

    private List<SplitGoodsDetails> splitGoodsDetailsList = new ArrayList<>();

    private List<DangerousGoods> dangerousGoods;
}
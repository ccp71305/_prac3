package com.inttra.mercury.booking.model.INTTRACommon.Artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.inttra.mercury.booking.model.Common.Artifacts.Volume;
import com.inttra.mercury.booking.model.Common.Artifacts.Weight;
import com.inttra.mercury.booking.model.INTTRACommon.Types.GoodsClassificationType;
import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@DynamoDBDocument
@Builder
public class PackageDetails {

    private Integer count;

    private String typeCode;
    private String typeValue;

    private String typeDescription;

    private String goodsDescription;

    private GoodsClassificationType goodsClassificationType;
    private String goodsClassificationValue;

    private Weight goodsGrossWeight;

    private Volume goodsGrossVolume;

    private List<GoodsReference> goodsReferences = new ArrayList<GoodsReference>();

    private List<String> marks = new ArrayList<String>();

    private OutOfGaugeDetails outOfGaugeDetails;

    private List<SplitGoodsDetails> splitGoodsDetailsList = new ArrayList<SplitGoodsDetails>();

    public void addSplitGoodsDetail(SplitGoodsDetails splitGoodsDetails) {
        if (this.splitGoodsDetailsList == null) {
            this.splitGoodsDetailsList = new ArrayList<SplitGoodsDetails>();
        }
        this.splitGoodsDetailsList.add(splitGoodsDetails);
    }

    public void addGoodsReference(GoodsReference goodsReference) {
        if (goodsReferences == null) {
            this.goodsReferences = new ArrayList<GoodsReference>();
        }
        goodsReferences.add(goodsReference);
    }

    public void addPackageMark(String mark) {
        if (marks == null) {
            marks = new ArrayList<String>();
        }

        marks.add(mark);
    }
}


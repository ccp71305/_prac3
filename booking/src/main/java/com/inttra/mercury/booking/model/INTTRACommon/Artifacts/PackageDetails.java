package com.inttra.mercury.booking.model.INTTRACommon.Artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.inttra.mercury.booking.model.Common.Artifacts.Volume;
import com.inttra.mercury.booking.model.Common.Artifacts.Weight;
import com.inttra.mercury.booking.model.Common.Types.VolumeType;
import com.inttra.mercury.booking.model.Common.Types.WeightType;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.GoodsReference;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.HazardousGoodsDetail;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.OutOfGaugeDetails;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.SplitGoodsDetails;
import com.inttra.mercury.booking.model.INTTRACommon.Types.GoodsClassificationType;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@DynamoDBDocument
public class PackageDetails {

  private Integer count;

  private String typeCode;
  private String typeValue;

  private String goodsDescription;

  private GoodsClassificationType goodsClassificationType;
  private String goodsClassificationValue;

  private Weight goodsGrossWeight;

  private Volume goodsGrossVolume;

  private List<GoodsReference> goodsReferences = new ArrayList<GoodsReference>();

  private List<String> marks = new ArrayList<String>();

  private OutOfGaugeDetails outOfGaugeDetails;

  private List<SplitGoodsDetails> splitGoodsDetailsList = new ArrayList<SplitGoodsDetails>();

  private List<HazardousGoodsDetail> hazardousGoodsDetailList =
      new ArrayList<HazardousGoodsDetail>();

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

  public void addHazardousGoodsDetail(HazardousGoodsDetail hazardousGoodsDetail) {
    if (this.hazardousGoodsDetailList == null) {
      this.hazardousGoodsDetailList = new ArrayList<HazardousGoodsDetail>();
    }

    this.hazardousGoodsDetailList.add(hazardousGoodsDetail);
  }
}

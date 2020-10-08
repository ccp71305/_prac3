package com.inttra.mercury.shippinginstruction.model.Common;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.inttra.mercury.shippinginstruction.model.Common.Artifacts.SplitGoodsDetails;
import com.inttra.mercury.shippinginstruction.model.Common.Types.UOMTypeValues;
import com.inttra.mercury.shippinginstruction.model.INTTRACommon.Types.ChargeType;
import com.inttra.mercury.shippinginstruction.model.INTTRACommon.Types.LocationIdentifierType;
import com.inttra.mercury.shippinginstruction.model.INTTRACommon.Types.PaymentTermType;
import com.inttra.mercury.shippinginstruction.model.request.artifacts.SISplitGoods;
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
@JsonPropertyOrder({"lineItemNumber", "paymentTerm", "chargeLocation"})
public class Cargo {

    private String lineItemNumber;
    @ApiModelProperty(value = "Outer, Inner, Inner-Inner")
    private SIPackageLevelType packingLevel;
    private String packageCount;
    private String packageTypeCode;
    private String packageTypeDescription;
    private List<String> hsCode = new ArrayList<String>();
    private List<String> scheduleBNumber = new ArrayList<String>();
    private List<String> ncmCode = new ArrayList<String>();
    private List<String> cargoDescription = new ArrayList<String>();
    private List<String> marksAndNumbers = new ArrayList<String>();
    private String cargoGrossWeight;
    @ApiModelProperty(value = "KGM, LBR")
    private UOMTypeValues cargoGrossWeightUOM;
    private String cargoGrossVolume;
    @ApiModelProperty(value = "FTQ, MTQ")
    private UOMTypeValues cargoGrossVolumeUOM;
    private List<String> consigneeOrderNumber = new ArrayList<String>();
    private List<String> contractNumber = new ArrayList<String>();
    private List<String> purchaseOrderNumber = new ArrayList<String>();
    private List<String> skuNumber = new ArrayList<String>();
    private List<String> tliOrscn = new ArrayList<String>();
    private List<String> vehicleIdentificationNumber = new ArrayList<String>();
    private List<String> transactionNumber = new ArrayList<String>();
    private List<String> pcin = new ArrayList<String>();
    private List<String> csn = new ArrayList<String>();
    private List<String> mcin = new ArrayList<String>();
    private Party actualShipper;
    private Party actualConsignee;
    private List<DangerousGoods> dangerousGoods = new ArrayList<DangerousGoods>();
    private List<SplitGoodsDetails> splitGoodsDetails = new ArrayList<SplitGoodsDetails>();
}

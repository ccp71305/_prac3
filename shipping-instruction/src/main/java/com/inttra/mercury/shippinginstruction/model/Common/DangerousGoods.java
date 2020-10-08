package com.inttra.mercury.shippinginstruction.model.Common;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.inttra.mercury.shippinginstruction.model.Common.Artifacts.Contact;
import com.inttra.mercury.shippinginstruction.model.Common.Artifacts.SplitGoodsDetails;
import com.inttra.mercury.shippinginstruction.model.Common.Artifacts.Volume;
import com.inttra.mercury.shippinginstruction.model.Common.Artifacts.Weight;
import com.inttra.mercury.shippinginstruction.model.Common.Types.DangerType;
import com.inttra.mercury.shippinginstruction.model.Common.Types.HazMatSubstanceType;
import com.inttra.mercury.shippinginstruction.model.Common.Types.MarinePollutantType;
import com.inttra.mercury.shippinginstruction.model.Common.Types.ShipmentFlashPointType;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@DynamoDBDocument
@Builder
@AllArgsConstructor
public class DangerousGoods {

    private String code;
    private String versionNumber;
    private String  substanceNumber;
    private String undgNumber;
    private String shipmentFlashpoint;
    @ApiModelProperty(value = "CEL, FAH")
    private ShipmentFlashPointType shipmentFlashPointType;
    @ApiModelProperty(value = "GreatDanger, MediumDanger, MinorDanger")
    private DangerType packageDangerType;
    private String emsNumber;
    private String termCardNumber;
    private String imoCode1;
    private String imoCode2;
    private String additionalInformation;
    private String radioActiveAdditionalInformation;
    private String hazardInformation;
    private String regulatoryInformation;
    private String packagingInformation;
    private Boolean emptyUncleanedReceptacle;
    @ApiModelProperty(value = "Solid, Liquid, Gas")
    private HazMatSubstanceType substanceType;
    private Boolean inhalantHazard;
    @ApiModelProperty(value = "NotMarinePollutant, MarinePollutant, SevereMarinePollutant")
    private MarinePollutantType marinePollutant;
    private String shippingName;
    private Boolean limitedQuantities;
    private String technicalName;
    private List<Contact> contacts = new ArrayList<Contact>();
    private Weight netNetWeight;
    private Volume netVolume;
    private SplitGoodsDetails splitGoodsDetails;
}

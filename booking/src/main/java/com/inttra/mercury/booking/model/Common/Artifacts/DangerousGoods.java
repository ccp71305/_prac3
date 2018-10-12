package com.inttra.mercury.booking.model.Common.Artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.inttra.mercury.booking.model.Common.Types.TemperatureType;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.SplitGoodsDetails;
import com.inttra.mercury.booking.model.INTTRACommon.Types.HazMatSubstanceType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.MarinePollutantType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PackingGroupCodeType;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.Valid;
import javax.validation.constraints.Size;
import java.util.List;

@Data
@NoArgsConstructor
@DynamoDBDocument
public class DangerousGoods {

    @JsonIgnore
    public static final String ERROR_999990 = "999990";

    @Size(max = 7, message = ERROR_999990)
    private String code;

    @Size(max = 7, message = ERROR_999990)
    private String substanceNumber;

    @Size(max = 10, message = ERROR_999990)
    private String versionNumber;

    @Size(max = 4, message = ERROR_999990)
    private String undgNumber;

    @Size(max = 3, message = ERROR_999990)
    private String shipmentFlashPoint;

    private TemperatureType shipmentFlashPointType;

    private PackingGroupCodeType packingGroupCodeType;

    @Size(max = 6, message = ERROR_999990)
    private String emsNumber;

    @Size(max = 10, message = ERROR_999990)
    private String termCardNumber;

    @Size(max = 4, message = ERROR_999990)
    private  String imoCode1;

    @Size(max = 4, message = ERROR_999990)
    private  String imoCode2;

    @Size(max = 4, message = ERROR_999990)
    private  String imoCode3;

    @Size(max = 1024, message = ERROR_999990)
    private String additionalInformation;

    @Size(max = 1024, message = ERROR_999990)
    private String radioActiveAdditionalInformation;

    @Size(max = 1024, message = ERROR_999990)
    private String hazardInformation;

    @Size(max = 1024, message = ERROR_999990)
    private String regulatoryInformation;

    @Size(max = 512, message = ERROR_999990)
    private String packagingInformation;

    private boolean emptyUncleanedReceptacle;

    private HazMatSubstanceType substanceType;

    private boolean inhalantHazard;

    private MarinePollutantType marinePollutant;

    @Size(max = 512, message = ERROR_999990)
    private String shippingName;

    private boolean limitedQuantities;

    @Size(max = 512, message = ERROR_999990)
    private  String technicalName;

    @Valid
    private List<Contact> contacts;

    @Valid
    private Weight netNetWeight;

    @Valid
    private Volume netVolume;

    @Valid
    private RadioActivityMeasure radioactivity;

    @Valid
    private AcidConcentration acidConcentration;

    @Valid
    private List<SplitGoodsDetails> splitGoodsDetails;
}

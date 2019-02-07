package com.inttra.mercury.booking.model.Common.Artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.inttra.mercury.booking.model.Common.Types.TemperatureType;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.SplitGoodsDetails;
import com.inttra.mercury.booking.model.INTTRACommon.Types.DangerType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.HazMatSubstanceType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.MarinePollutantType;
import com.inttra.mercury.booking.model.request.validation.CargoValidations;

import java.util.List;

import javax.validation.Payload;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@DynamoDBDocument
@Builder
@AllArgsConstructor
public class DangerousGoods {

    @JsonIgnore
    public static final String ERROR_999990 = "999990";

    @JsonIgnore
    private static final String ERROR_666660 = "666660";
    
    @JsonIgnore
    public static final String ERROR_996001 = "996001";

    @JsonIgnore
    public static final String ERROR_996002 = "996002";

    @Size(max = 7, message = ERROR_999990)
    @NotNull(message = ERROR_996001, payload = CargoValidations.Error996001MessageGenerator.class)
    @ApiModelProperty(required = true, value = "Primary IMO Code")
    private String code;

    @Size(max = 7, message = ERROR_999990)
    private String substanceNumber;

    @Size(max = 10, message = ERROR_999990)
    @ApiModelProperty(value = "Version of the Primary IMO code")
    private String versionNumber;

    @NotNull(message = ERROR_666660)
    @Pattern(regexp = "\\d{1,4}", message = ERROR_996002, payload = CargoValidations.Error996002MessageGenerator.class)
    @ApiModelProperty(required = true, value = "UN Number")
    private String undgNumber;

    @Size(max = 5, message = ERROR_999990)
    @ApiModelProperty(value = "Flashpoint temperature Up to 1 decimal place. Up to 5 char, including sign and decimal point. Positive or negative. Required if shipmentFlashPointType is provided.")
    private String shipmentFlashpoint;

    @ApiModelProperty(value = "Temperature unit. Required if shipment Flashpoint is provided. ")
    private TemperatureType shipmentFlashPointType;

    private DangerType packageDangerType;

    @Size(max = 6, message = ERROR_999990)
    private String emsNumber;

    @Size(max = 10, message = ERROR_999990)
    private String termCardNumber;

    @Size(max = 4, message = ERROR_999990)
    @ApiModelProperty(value = "Secondary IMO Code")
    private  String imoCode1;

    @Size(max = 4, message = ERROR_999990)
    @ApiModelProperty(value = "Tertiary IMO Code")
    private  String imoCode2;

    @Size(max = 1024, message = ERROR_999990)
    private String additionalInformation;

    @Size(max = 1024, message = ERROR_999990)
    private String radioActiveAdditionalInformation;

    @Size(max = 1024, message = ERROR_999990)
    private String hazardInformation;

    @Size(max = 1024, message = ERROR_999990)
    private String regulatoryInformation;

    @Size(max = 17, message = ERROR_999990)
    @ApiModelProperty(value = "IBC Package Code")
    private String packagingInformation;

    @ApiModelProperty(value = "True for Empty, Uncleaned Receptacle selection")
    private boolean emptyUncleanedReceptacle;

    private HazMatSubstanceType substanceType;

    private boolean inhalantHazard;

    private MarinePollutantType marinePollutant;

    @Size(max = 1024, message = ERROR_999990)
    @ApiModelProperty(required = true, value = "Proper Shipper Name")
    private String shippingName;

    @ApiModelProperty(value = "True if hazardous goods in limited quantities")
    private boolean limitedQuantities;

    @Size(max = 1024, message = ERROR_999990)
    private String technicalName;

    @Valid
    @ApiModelProperty(value = "Could be required for Carrier.")
    private List<Contact> contacts;

    @Valid
    @ApiModelProperty(value = "Net-Net Weight of hazardoous cargo.")
    private Weight netNetWeight;

    @Valid
    @ApiModelProperty(value = "Net Volume of hazardous cargo.")
    private Volume netVolume;

    @Valid
    private RadioactivityMeasure radioactivity;

    @Valid
    private AcidConcentration acidConcentration;

    @Valid
    private List<SplitGoodsDetails> splitGoodsDetails;
}

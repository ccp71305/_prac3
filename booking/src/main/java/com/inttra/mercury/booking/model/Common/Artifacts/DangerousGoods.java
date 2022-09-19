package com.inttra.mercury.booking.model.Common.Artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.inttra.mercury.booking.model.Common.Types.TemperatureType;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.SplitGoodsDetails;
import com.inttra.mercury.booking.model.INTTRACommon.Types.DangerType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.ExceptedQuantity;
import com.inttra.mercury.booking.model.INTTRACommon.Types.HazMatSubstanceType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.MarinePollutantType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.SegregationGroup;
import com.inttra.mercury.booking.model.request.artifacts.BRReference;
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


    @Pattern(regexp = "\\d{1,4}", message = ERROR_996002, payload = CargoValidations.Error996002MessageGenerator.class)
    @ApiModelProperty(required = true, value = "UNDG Number Variant")
    private String undgNumberVariant;

    @Size(max = 5, message = ERROR_999990)
    @ApiModelProperty(value = "Flashpoint temperature Up to 1 decimal place. Up to 5 char, including sign and decimal point. Positive or negative. Required if shipmentFlashPointType is provided.")
    private String shipmentFlashpoint;

    @ApiModelProperty(value = "Temperature unit. Required if shipment Flashpoint is provided. ")
    private TemperatureType shipmentFlashPointType;

    @ApiModelProperty(value = "Temperature at which emergency procedures shall be implemented. ")
    private String emergencyTemperature;

    @ApiModelProperty(value = "UOM for temperature at which emergency procedures shall be implemented. ")
    private TemperatureType emergencyTemperatureType;

    @ApiModelProperty(value = "Maximum temperature ay which certain substance (such as organic peroxides and self reactive and related substances) can be safely transported for a prolonged period of time. ")
    private String controlTemperature;

    @ApiModelProperty(value = "UOM for maximum temperature ay which certain substance (such as organic peroxides and " +
            "self reactive and related substances) can be safely transported for a prolonged period of time.")
    private TemperatureType controlTemperatureType;

    @ApiModelProperty(value = "Lowest temperature in which self-accelerating polymerization may occur in a substance. ")
    private String sadp;

    @ApiModelProperty(value = "UOM for Lowest temperature in which self-accelerating polymerization may occur in a " +
            "substance. ")
    private TemperatureType sadpType;

    @ApiModelProperty(value = "Lowest temperature in which self-accelerating decomposition may occur in a substance. ")
    private String sadt;

    @ApiModelProperty(value = "UOM for Lowest temperature in which self-accelerating decomposition may occur in a " +
            "substance. ")
    private TemperatureType sadtType;

    @ApiModelProperty(value = "Date by when the refrigerated liquid needs to be delivered. ")
    private Date endOfHoldingTime;

    @ApiModelProperty(value = "Grouping of Dangerous Goods having certain similar chemical properties. ")
    private SegregationGroup segregationGroup;

    @ApiModelProperty(value = "Indicated if NA Number is applicable for US shipments. ")
    private boolean naNumberApplicable;

    @ApiModelProperty(value = "DG per US laws - sailing from/to US. ")
    private boolean reportableQuantity;

    @ApiModelProperty(value = "US HAZ Substances. Emergency Response Guide Number is a 3-digit code. In some cases, the letter ”P” follows the digits.")
    @Size(max = 5, message = ERROR_999990)
    private String emergencyResponseGuideNumber;

    @ApiModelProperty(value = "Date and time when the container was fumigated.")
    private Date fumigationDateAndTime;

    @ApiModelProperty(value = "Type and amount of Fumigant used. ")
    private String fumigationTypeAndAmount;

    @ApiModelProperty(value = "ontract reference for the emergency DG support provided by an external 3rd party " +
            "vendor. Emergency support is sub-contracted to an external vendor. ")
    private List<BRReference> emergencySupportContractReference;

    @ApiModelProperty(value = "Alpha-numeric code for indicating the maximum quantity per inner and outer packing for transporting dangerous good as excepted quantities as per Chapter 3.5. ")
    private ExceptedQuantity exceptedQuantity;

    private DangerType packageDangerType;

    @Size(max = 6, message = ERROR_999990)
    private String emsNumber;

    @Size(max = 10, message = ERROR_999990)
    @ApiModelProperty(value = "Number of the card providing details on procedures for emergencies during " +
            "transportation according to ADR. ")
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
    @ApiModelProperty(value = "Code that refers to the relevant IBC instructions for transportation.")
    private String packagingInformation;

    @ApiModelProperty(value = "True for Empty, Uncleaned Receptacle selection")
    private boolean emptyUncleanedReceptacle;

    private HazMatSubstanceType substanceType;

    private boolean inhalantHazard;

    private MarinePollutantType marinePollutant;

    @Size(max = 1024, message = ERROR_999990)
    @ApiModelProperty(required = true, value = "Proper Shipper Name")
    private String shippingName;

    @ApiModelProperty(value = "True if waste is being shipped")
    private boolean waste;

    @ApiModelProperty(value = "True if shipped dangerous good is hot")
    private boolean hot;

    @ApiModelProperty(value = "True if hazardous goods in limited quantities")
    private boolean limitedQuantities;

    @Size(max = 1024, message = ERROR_999990)
    private String technicalName;

    @Valid
    @ApiModelProperty(value = "Could be required for Carrier.")
    private List<Contact> contacts;

    @Valid
    @ApiModelProperty(value = "Net Weight of hazardoous cargo.")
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

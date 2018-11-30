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
    public static final String ERROR_215147 = "215147";
    
    @JsonIgnore
    public static final String ERROR_996001 = "996001";

    @JsonIgnore
    public static final String ERROR_996002 = "996002";

    @Size(max = 7, message = ERROR_999990)
    @NotNull(message = ERROR_996001, payload = CargoValidations.Error996001MessageGenerator.class)
    private String code;

    @Size(max = 7, message = ERROR_999990)
    private String substanceNumber;

    @Size(max = 10, message = ERROR_999990)
    private String versionNumber;

    @NotNull(message = ERROR_666660)
    @Pattern(regexp = "\\d{1,4}", message = ERROR_996002, payload = CargoValidations.Error996002MessageGenerator.class)
    private String undgNumber;

    @Size(max = 5, message = ERROR_999990)
    private String shipmentFlashpoint;

    private TemperatureType shipmentFlashPointType;

    private DangerType packageDangerType;

    @Size(max = 6, message = ERROR_999990)
    private String emsNumber;

    @Size(max = 10, message = ERROR_999990)
    private String termCardNumber;

    @Size(max = 4, message = ERROR_999990)
    private  String imoCode1;

    @Size(max = 4, message = ERROR_999990)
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
    private String packagingInformation;

    private boolean emptyUncleanedReceptacle;

    private HazMatSubstanceType substanceType;

    private boolean inhalantHazard;

    private MarinePollutantType marinePollutant;

    @NotNull(message = ERROR_215147)
    @Size(max = 1024, message = ERROR_999990)
    private String shippingName;

    private boolean limitedQuantities;

    @Size(max = 1024, message = ERROR_999990)
    private String technicalName;

    @Valid
    private List<Contact> contacts;

    @Valid
    private Weight netNetWeight;

    @Valid
    private Volume netVolume;

    @Valid
    private RadioactivityMeasure radioactivity;

    @Valid
    private AcidConcentration acidConcentration;

    @Valid
    private List<SplitGoodsDetails> splitGoodsDetails;
}

package com.inttra.mercury.booking.model.INTTRACommon.Artifacts;

import java.util.ArrayList;
import java.util.List;

import javax.validation.Valid;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;
import com.inttra.mercury.booking.model.Common.Artifacts.AirFlow;
import com.inttra.mercury.booking.model.Common.Artifacts.HumidityPercentage;
import com.inttra.mercury.booking.model.Common.Artifacts.Temperature;
import com.inttra.mercury.booking.model.INTTRACommon.Types.VentSettingType;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@DynamoDBDocument
public class ReeferDetails {

    private Boolean inactiveReeferIndicator;

    @Valid
    private Temperature temperature;

    @DynamoDBTypeConvertedEnum 
    private VentSettingType ventSetting;

    @Valid
    private AirFlow airFlow;

    private Boolean humidificationRequested;

    @Valid
    private HumidityPercentage humidityPercentage;

    private Boolean gensetRequested;

    private Boolean controlledAtmosphereRequested;

    @Valid
    private List<ControlledAtmosphereSetting> controlledAtmosphereSettings =
        new ArrayList<ControlledAtmosphereSetting>();

    private Boolean superFreezerRequested;

    private Boolean intransitColdSterilizationRequested;

    private String usdProbesCount;

    private String reeferProbesCount;

    private String temperatureVariance;

    private String temperatureControlInstructions;

    @Valid
    private ReeferParty reeferParties;

    public void addControlledAtmosphereSetting(
        ControlledAtmosphereSetting controlledAtmosphereSetting) {
        if (this.controlledAtmosphereSettings == null) {
            this.controlledAtmosphereSettings = new ArrayList<ControlledAtmosphereSetting>();
        }

        this.controlledAtmosphereSettings.add(controlledAtmosphereSetting);
    }
}

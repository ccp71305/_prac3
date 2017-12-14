package com.inttra.mercury.booking.model.INTTRACommon.Artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;

import com.inttra.mercury.booking.model.Common.Types.TemperatureType;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.ControlledAtmosphereSetting;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.ReeferParty;
import com.inttra.mercury.booking.model.INTTRACommon.Types.AirFlowType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.HumidityPercentageType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.VentSettingType;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@DynamoDBDocument
public class ReeferDetails {

  private Boolean inactiveReeferIndicator;

  private TemperatureType temperatureType;

  private BigDecimal temparatureValue;

  @DynamoDBTypeConvertedEnum
  private VentSettingType ventSetting;

  @DynamoDBTypeConvertedEnum
  private AirFlowType airFlowType;

  private BigDecimal airFlowValue;

  private Boolean humidificationRequested;

  private HumidityPercentageType humidityPercentageType;

  private BigDecimal humidityPercentageValue;

  private Boolean gensetRequested;

  private Boolean controlledAtmosphereRequested;

  private List<ControlledAtmosphereSetting> controlledAtmosphereSettings =
      new ArrayList<ControlledAtmosphereSetting>();

  private Boolean superFreezerRequested;

  private Boolean intransitColdSterilizationRequested;

  private String usdProbesCount;

  private String reeferProbesCount;

  private String temperatureVariance;

  private String temperatureControlInstructions;

  private ReeferParty reeferParties;

  public void addControlledAtmosphereSetting(
      ControlledAtmosphereSetting controlledAtmosphereSetting) {
    if (this.controlledAtmosphereSettings == null) {
      this.controlledAtmosphereSettings = new ArrayList<ControlledAtmosphereSetting>();
    }

    this.controlledAtmosphereSettings.add(controlledAtmosphereSetting);
  }
}

package com.inttra.mercury.booking.model.INTTRACommon.Artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;
import com.inttra.mercury.booking.model.INTTRACommon.Types.ControlledAtmosphereGasType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.ControlledAtmosphereSettingType;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@DynamoDBDocument
public class ControlledAtmosphereSetting {

    @DynamoDBTypeConvertedEnum 
    private ControlledAtmosphereGasType gasType;

    private ControlledAtmosphereSettingType controlledAtmosphereSettingType;

    private String controlledAtmosphereSettingValue;
}

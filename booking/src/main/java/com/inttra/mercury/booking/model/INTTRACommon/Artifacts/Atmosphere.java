package com.inttra.mercury.booking.model.INTTRACommon.Artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;
import com.inttra.mercury.booking.model.INTTRACommon.Types.GasType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.AtmosphereSettingType;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@DynamoDBDocument
public class Atmosphere {

    @DynamoDBTypeConvertedEnum 
    private GasType gasType;

    private AtmosphereSettingType atmosphereSettingType;

    private String settingValue;
}

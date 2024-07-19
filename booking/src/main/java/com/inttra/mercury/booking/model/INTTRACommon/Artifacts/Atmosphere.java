package com.inttra.mercury.booking.model.INTTRACommon.Artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.inttra.mercury.booking.model.INTTRACommon.Types.GasType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.AtmosphereSettingType;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Data
@NoArgsConstructor
@DynamoDBDocument
public class Atmosphere {
    @JsonIgnore
    private static final String ERROR_666660 = "666660";

    @JsonIgnore
    public static final String ERROR_999990 = "999990";

    @NotNull(message = ERROR_666660)
    @DynamoDBTypeConvertedEnum 
    private GasType gasType;

    @ApiModelProperty(value = "Nitrogen, Oxygen and CO / Humidity")
    private AtmosphereSettingType atmosphereSettingType;

    @Size(max = 18, message = ERROR_999990)
    private String settingValue;
}

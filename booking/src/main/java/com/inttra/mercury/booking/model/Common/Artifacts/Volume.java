package com.inttra.mercury.booking.model.Common.Artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.inttra.mercury.booking.model.Common.Types.VolumeType;

import jakarta.validation.constraints.Size;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@AllArgsConstructor
@NoArgsConstructor
@DynamoDBDocument
@Builder
public class Volume {
    public static final String ERROR_999990 = "999990";

    @ApiModelProperty(value = "Volume unit.")
    private VolumeType volumeType;

    @Size(max = 18, message = ERROR_999990)
    @ApiModelProperty(value = "Volume Value required if Volume Type provided.")
    private String volumeValue;

    // volume is invalid if precision exceeds 4 places, contains more than one decimal and contains commas
    public static boolean isInvalidVolume (String stringVolumeValue) {
        return (stringVolumeValue.contains(",") || (stringVolumeValue.contains(".") && (stringVolumeValue.length() - stringVolumeValue.indexOf(".") - 1) > 4));
    }
}

package com.inttra.mercury.booking.model.INTTRACommon.Artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.inttra.mercury.booking.model.INTTRACommon.Types.ManifestFilerType;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.Size;

@Data
@NoArgsConstructor
@DynamoDBDocument
public class ManifestFiler {
    public static final String ERROR_999990 = "999990";

    @ApiModelProperty(value =
            "Carrier - Not Used\n" +
            "NotCarrier - Not Used\n" +
            "Customer\n" +
            "Carrier_NVO"
    )
    private ManifestFilerType filer;

    @Size(max = 4, message = ERROR_999990)
    @ApiModelProperty(value = "Not validated against SCAC table - required for Carrier_NVO")
    private String filerID;
}

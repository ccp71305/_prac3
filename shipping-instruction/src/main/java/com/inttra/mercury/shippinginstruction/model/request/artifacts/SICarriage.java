package com.inttra.mercury.shippinginstruction.model.request.artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;
import com.inttra.mercury.shippinginstruction.model.INTTRACommon.Types.TransportModeType;
import com.inttra.mercury.shippinginstruction.model.INTTRACommon.Types.TransportStageType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.Size;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@DynamoDBDocument
public class SICarriage {

    @DynamoDBTypeConvertedEnum
    private TransportStageType stage;

    @Size(max = 4)
    private String carrierScac;

    @DynamoDBTypeConvertedEnum
    private TransportModeType mode;

    @Size(max = 35)
    private String vesselName;

    @Size(max = 11)
    private String lloydsCode;

    @Size(max = 17)
    private String conveyanceNumber;
}

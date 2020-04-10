package com.inttra.mercury.shippinginstruction.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.inttra.mercury.shippinginstruction.model.INTTRACommon.Types.TransportModeType;
import com.inttra.mercury.shippinginstruction.model.INTTRACommon.Types.TransportStageType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.Size;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@DynamoDBDocument
public class Carriage {

    private TransportStageType stage;

    @Size(max = 4)
    private String carrierScac;

    private TransportModeType mode;

    @Size(max = 35)
    private String vesselName;

    @Size(max = 35)
    private String lloydsCode;

    @Size(max = 17)
    private String conveyanceNumber;
}

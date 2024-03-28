package com.inttra.mercury.shippinginstruction.model.request.artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.inttra.mercury.shippinginstruction.model.INTTRACommon.Artifacts.Measurement;
import com.inttra.mercury.shippinginstruction.model.INTTRACommon.Types.AirFlowUomType;
import com.inttra.mercury.shippinginstruction.model.INTTRACommon.Types.TemperatureUomType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.Valid;
import java.util.List;

@Data
@NoArgsConstructor
@DynamoDBDocument
@Builder
@AllArgsConstructor
public class SIReeferDetail {
    private Boolean inactive;

    @Valid
    private Measurement<TemperatureUomType> temperature;

    @Valid
    private Measurement<AirFlowUomType> airFlow;

    private List<String> temperatureControlInstructions;
}

package com.inttra.mercury.booking.model.INTTRACommon.Artifacts;

import jakarta.validation.Valid;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@DynamoDBDocument
@Builder
public class CargoLine {

    private Integer lineNumber;

    @Valid
    private OuterPackage outerPackage;
}

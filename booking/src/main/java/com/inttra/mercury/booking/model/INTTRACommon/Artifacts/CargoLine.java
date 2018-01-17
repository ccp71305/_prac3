package com.inttra.mercury.booking.model.INTTRACommon.Artifacts;

import java.math.BigInteger;

import javax.validation.Valid;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@DynamoDBDocument
public class CargoLine {

    private BigInteger lineNumber;

    @Valid
    private OuterPackage outerPackage;
}

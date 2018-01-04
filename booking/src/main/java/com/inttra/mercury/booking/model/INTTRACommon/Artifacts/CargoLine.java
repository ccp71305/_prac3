package com.inttra.mercury.booking.model.INTTRACommon.Artifacts;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;

import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.OuterPackage;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@DynamoDBDocument
public class CargoLine {

  private BigInteger lineNumber;

  private OuterPackage outerPackage;
}

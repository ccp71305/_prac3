package com.inttra.mercury.booking.model.INTTRACommon.Artifacts;

import javax.measure.Quantity;
import javax.measure.quantity.Length;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverted;
import com.inttra.mercury.booking.dynamodb.QuantityTypeConverter;

import com.inttra.mercury.booking.model.Common.Types.DimensionType;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@DynamoDBDocument
public class OutOfGaugeDetails {

  private DimensionType lengthDimensionType;

  private BigDecimal lengthValue;

  private DimensionType widthDimensionType;

  private BigDecimal widthValue;

  private DimensionType heightDimensionType;

  private BigDecimal heightValue;
}

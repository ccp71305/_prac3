package com.inttra.mercury.booking.carrierrule.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverted;
import com.inttra.mercury.booking.dynamodb.ListOfChargeTypeConverter;
import com.inttra.mercury.booking.model.INTTRACommon.Types.ChargeType;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@DynamoDBDocument
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CarrierRuleParameters {

	@DynamoDBTypeConverted(converter = ListOfChargeTypeConverter.class)
	private List<ChargeType> chargeTypes;

}

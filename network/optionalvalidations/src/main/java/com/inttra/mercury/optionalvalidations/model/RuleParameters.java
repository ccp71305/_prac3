package com.inttra.mercury.optionalvalidations.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverted;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@DynamoDBDocument
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RuleParameters {

	@DynamoDBTypeConverted(converter = ListOfChargeTypeConverter.class)
	private List<ChargeType> chargeTypes;

	@DynamoDBTypeConverted(converter = ListOfPartyRoleConverter.class)
	private List<PartyRole> partyRoles;

}

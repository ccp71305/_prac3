package com.inttra.mercury.booking.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;

import lombok.Data;
import lombok.NoArgsConstructor;

@DynamoDBDocument
@Data
@NoArgsConstructor
public class Party {
	
	@DynamoDBTypeConvertedEnum
	private PartyRole role;
	
	private String partyId;
	
	private String name;
	
	public Party(PartyRole role, String partyId) {
		this(role, partyId, null);
	}
	
	public Party(PartyRole role, String partyId, String name) {
		this.role = role;
		this.partyId = partyId;
		this.name = name;
	}

}

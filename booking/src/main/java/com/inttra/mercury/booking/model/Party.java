package com.inttra.mercury.booking.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;

import lombok.EqualsAndHashCode;
import lombok.ToString;

@DynamoDBDocument
@EqualsAndHashCode
@ToString
public class Party {
	
	private PartyRole role;
	
	private String partyId;
	
	public Party() {
		super();
	}
	
	public Party(PartyRole role, String partyId) {
		this.role = role;
		this.partyId = partyId;
	}

	@DynamoDBTypeConvertedEnum
	public PartyRole getRole() {
		return role;
	}

	public void setRole(PartyRole role) {
		this.role = role;
	}

	public String getPartyId() {
		return partyId;
	}

	public void setPartyId(String partyId) {
		this.partyId = partyId;
	}

}

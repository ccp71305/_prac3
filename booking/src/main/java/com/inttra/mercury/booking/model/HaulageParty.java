package com.inttra.mercury.booking.model;

import java.util.ArrayList;
import java.util.List;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@DynamoDBDocument
public class HaulageParty {

	private HaulagePartyType role;
	
	private Party identifier;
	
	private String name;
	
	private String dunsNumber;
	
	private String passthroughCode;
	
	private Address address;
	
	private List<EquipmentContact> contacts = new ArrayList<EquipmentContact>();
	
	public void addContact(EquipmentContact contact) {
		contacts.add(contact);
	}
}

package com.inttra.mercury.booking.model;

import java.util.ArrayList;
import java.util.List;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@DynamoDBDocument
public class CommunicationDetails {
	
	private List<String> phones = new ArrayList<String>();
	
	private List<String> faxes = new ArrayList<String>();
	
	private List<String> emails = new ArrayList<String>();
	
	public void addPhone(String phone) {
		phones.add(phone);
	}
	
	public void addFax(String fax) {
		faxes.add(fax);
	}
	
	public void addEmail(String email) {
		emails.add(email);
	}

}

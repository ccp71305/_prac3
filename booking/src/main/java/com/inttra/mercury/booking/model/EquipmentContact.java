package com.inttra.mercury.booking.model;

import lombok.EqualsAndHashCode;

@EqualsAndHashCode
public class EquipmentContact {

	private String name;
	
	private CommunicationDetails communicationDetails;
	
	public EquipmentContact() {
		super();
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public CommunicationDetails getCommunicationDetails() {
		return communicationDetails;
	}

	public void setCommunicationDetails(CommunicationDetails communicationDetails) {
		this.communicationDetails = communicationDetails;
	}

}

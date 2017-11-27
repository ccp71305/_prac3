package com.inttra.mercury.booking.model;

import java.util.ArrayList;
import java.util.List;

import lombok.EqualsAndHashCode;

@EqualsAndHashCode
public class CommunicationDetails {
	
	private List<String> phones = new ArrayList<String>();
	
	private List<String> faxes = new ArrayList<String>();
	
	private List<String> emails = new ArrayList<String>();

	public CommunicationDetails() {
		super();
	}

	public List<String> getPhones() {
		return phones;
	}

	public void setPhones(List<String> phones) {
		this.phones = phones;
	}

	public List<String> getFaxes() {
		return faxes;
	}

	public void setFaxes(List<String> faxes) {
		this.faxes = faxes;
	}

	public List<String> getEmails() {
		return emails;
	}

	public void setEmails(List<String> emails) {
		this.emails = emails;
	}

}

package com.inttra.mercury.booking.model;

import java.util.ArrayList;
import java.util.List;

import lombok.EqualsAndHashCode;

@EqualsAndHashCode
public class HaulageParty {

	private HaulagePartyType role;
	
	private Party identifier;
	
	private String name;
	
	private String dunsNumber;
	
	private String passthroughCode;
	
	private Address address;
	
	private List<EquipmentContact> contacts = new ArrayList<EquipmentContact>();
	
	public HaulageParty() {
		super();
	}

	public HaulagePartyType getRole() {
		return role;
	}

	public void setRole(HaulagePartyType role) {
		this.role = role;
	}

	public Party getIdentifier() {
		return identifier;
	}

	public void setIdentifier(Party identifier) {
		this.identifier = identifier;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getDunsNumber() {
		return dunsNumber;
	}

	public void setDunsNumber(String dunsNumber) {
		this.dunsNumber = dunsNumber;
	}

	public String getPassthroughCode() {
		return passthroughCode;
	}

	public void setPassthroughCode(String passthroughCode) {
		this.passthroughCode = passthroughCode;
	}

	public Address getAddress() {
		return address;
	}

	public void setAddress(Address address) {
		this.address = address;
	}

	public List<EquipmentContact> getContacts() {
		return contacts;
	}

	public void setContacts(List<EquipmentContact> contacts) {
		this.contacts = contacts;
	}
	
}

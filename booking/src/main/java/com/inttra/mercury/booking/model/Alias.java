package com.inttra.mercury.booking.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.EqualsAndHashCode;

@EqualsAndHashCode
@JsonIgnoreProperties(ignoreUnknown = true)
public class Alias {

    private final String ownerType = "PARTICIPANT";

    private Integer ownerId;
    
    private Integer refId;
    
    private String alias;
    
    private boolean prime;
    
    private boolean active;

	public Alias() {
		super();
	}

	public Integer getOwnerId() {
		return ownerId;
	}

	public void setOwnerId(Integer ownerId) {
		this.ownerId = ownerId;
	}

	public Integer getRefId() {
		return refId;
	}

	public void setRefId(Integer refId) {
		this.refId = refId;
	}

	public String getAlias() {
		return alias;
	}

	public void setAlias(String alias) {
		this.alias = alias;
	}

	public boolean isPrime() {
		return prime;
	}

	public void setPrime(boolean prime) {
		this.prime = prime;
	}

	public boolean isActive() {
		return active;
	}

	public void setActive(boolean active) {
		this.active = active;
	}

	public String getOwnerType() {
		return ownerType;
	}

}

package com.inttra.mercury.booking.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.EqualsAndHashCode;

@EqualsAndHashCode
@JsonIgnoreProperties(ignoreUnknown = true)
public class NetworkParticipant {

    private int id;

    private String name;

    private String inttraCompanyId;

    private Integer globalParentId;

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getInttraCompanyId() {
		return inttraCompanyId;
	}

	public void setInttraCompanyId(String inttraCompanyId) {
		this.inttraCompanyId = inttraCompanyId;
	}

	public Integer getGlobalParentId() {
		return globalParentId;
	}

	public void setGlobalParentId(Integer globalParentId) {
		this.globalParentId = globalParentId;
	}

    
}

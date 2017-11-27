package com.inttra.mercury.booking.model;

import lombok.EqualsAndHashCode;

@EqualsAndHashCode
public class PackageType {
	
	private String code;
	
	private String value;

	public PackageType() {
		super();
	}

	public String getCode() {
		return code;
	}

	public void setCode(String code) {
		this.code = code;
	}

	public String getValue() {
		return value;
	}

	public void setValue(String value) {
		this.value = value;
	}

}

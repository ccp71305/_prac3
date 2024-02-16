package com.inttra.mercury.bl.elasticsearch.query;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;

@JsonSerialize(using = PrefixSerializer.class)
public class Prefix implements QueryComponent<String> {

	private String name;

	private String value;

	public Prefix(String name, String value) {
		this.name = name;
		this.value = value;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getValue() {
		return value;
	}

	public void setValue(String value) {
		this.value = value;
	}
	
}

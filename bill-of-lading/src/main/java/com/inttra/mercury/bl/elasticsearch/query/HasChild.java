package com.inttra.mercury.bl.elasticsearch.query;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;

@JsonSerialize(using = HasChildSerializer.class)
public class HasChild {

	private String type;
	
	private Bool bool;
	
	public HasChild() {
		super();
	}
	
	public HasChild(String type, Bool bool) {
		this.type = type;
		this.bool = bool;
	}

	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}

	public Bool getBool() {
		return bool;
	}

	public void setBool(Bool bool) {
		this.bool = bool;
	}

}

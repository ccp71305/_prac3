package com.inttra.mercury.bl.elasticsearch.query;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;

@JsonSerialize(using = ExistsSerializer.class)
public class Exists implements QueryComponent<Void> {

	private String field;
	
	public Exists() {
		super();
	}
	
	public Exists(String field) {
		this.field = field;
	}

	public String getField() {
		return field;
	}

	public void setField(String field) {
		this.field = field;
	}

}

package com.inttra.mercury.bl.elasticsearch.query;

import java.util.List;

public class MultiMatch {

	private String query;
	
	private List<String> fields;

	public String getQuery() {
		return query;
	}

	public void setQuery(String query) {
		this.query = query;
	}

	public List<String> getFields() {
		return fields;
	}

	public void setFields(List<String> fields) {
		this.fields = fields;
	}
	
}

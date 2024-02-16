package com.inttra.mercury.bl.elasticsearch.query;

public class CompositeQuery implements QueryComponent<Bool> {

	private Bool bool;
	
	public CompositeQuery() {
		super();
	}
	
	public CompositeQuery(Bool bool) {
		this.bool = bool;
	}

	public Bool getBool() {
		return bool;
	}

	public void setBool(Bool bool) {
		this.bool = bool;
	}
	
}

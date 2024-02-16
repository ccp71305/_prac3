package com.inttra.mercury.bl.elasticsearch.query;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;

import java.util.AbstractList;

@JsonSerialize(using = MatchAllSerializer.class)
public class MatchAll<E> extends AbstractList<QueryComponent<E>> {

	private Double boost;
	
	@Override
	public QueryComponent<E> get(int index) {
		throw new IndexOutOfBoundsException();
	}

	@Override
	public int size() {
		return 0;
	}

	public Double getBoost() {
		return boost;
	}

	public void setBoost(Double boost) {
		this.boost = boost;
	}
	
	

}

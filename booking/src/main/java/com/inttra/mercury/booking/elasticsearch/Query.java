package com.inttra.mercury.booking.elasticsearch;

import java.util.HashMap;
import java.util.Map;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;

import lombok.Data;

@JsonSerialize(using = QuerySerializer.class)
@Data
public class Query {
	
	private long from;
	
	private long size;
	
	private Bool bool;
	
	private HasChild hasChild;
	
	private MultiMatch multiMatch;
	
	private Nested nested;
	
	private Sort sort;
	
	private SimpleQueryString simpleQueryString;
	
	private Map<String, Script> scriptFields = new HashMap<String, Script>();
	
	private Map<String, Aggregation> aggs = new HashMap<String, Aggregation>();

	Query(long from, long size) {
		super();
		if (from < 0) {
			throw new IllegalArgumentException(String.format("From parameter on query < 0: %d", from));
		}
		this.from = from;
		if (size < 1) {
			throw new IllegalArgumentException(String.format("Size parameter on query < 1: %d", size));
		}
		this.size = size;
	}
	
	public Query(long from, long size, Bool bool) {
		this(from, size);
		this.bool = bool;
	}
	
	public Query(long from, long size, MultiMatch multiMatch) {
		this(from, size);
		this.multiMatch = multiMatch;
	}
	
	public Query(long from, long size, Nested nested) {
		this(from, size);
		this.nested = nested;
	}
	
	public Query(long from, long size, HasChild hasChild) {
		this(from, size);
		this.hasChild = hasChild;
	}
	
	public Query(long from, long size, SimpleQueryString simpleStringQuery) {
		this(from, size);
		this.simpleQueryString = simpleStringQuery;
	}
	
}

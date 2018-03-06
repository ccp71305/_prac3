package com.inttra.mercury.booking.elasticsearch;

import java.util.HashMap;
import java.util.Map;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;

@JsonSerialize(using = QuerySerializer.class)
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
	
	public Bool getBool() {
		return bool;
	}

	public void setBool(Bool bool) {
		this.bool = bool;
	}

	public MultiMatch getMultiMatch() {
		return multiMatch;
	}

	public void setMultiMatch(MultiMatch multi_match) {
		this.multiMatch = multi_match;
	}

	public Nested getNested() {
		return nested;
	}

	public void setNested(Nested nested) {
		this.nested = nested;
	}

	public long getFrom() {
		return from;
	}

	public void setFrom(long from) {
		this.from = from;
	}

	public long getSize() {
		return size;
	}

	public void setSize(long size) {
		this.size = size;
	}

	public Sort getSort() {
		return sort;
	}

	public void setSort(Sort sort) {
		this.sort = sort;
	}

	public Map<String, Script> getScriptFields() {
		return scriptFields;
	}

	public void setScriptFields(Map<String, Script> scriptFields) {
		this.scriptFields = scriptFields;
	}
	
	public void addScriptField(String key, Script value) {
		scriptFields.put(key, value);
	}

	public HasChild getHasChild() {
		return hasChild;
	}

	public void setHasChild(HasChild hasChild) {
		this.hasChild = hasChild;
	}

	public SimpleQueryString getSimpleQueryString() {
		return simpleQueryString;
	}

	public void setSimpleQueryString(SimpleQueryString simpleStringQuery) {
		this.simpleQueryString = simpleStringQuery;
	}
	
}

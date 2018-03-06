package com.inttra.mercury.booking.elasticsearch;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;

@JsonSerialize(using = FieldSortSpecSerializer.class)
public class FieldSortSpec {
	
	private String field;
	
	private SortOrder sortOrder;
	
	private SortMode sortMode;

	public FieldSortSpec() {
		super();
	}
	
	public FieldSortSpec(String field, SortOrder sortOrder) {
		this(field, sortOrder, null);
	}
	
	public FieldSortSpec(String field, SortOrder sortOrder, SortMode sortMode) {
		this.field = field;
		this.sortOrder = sortOrder;
		this.sortMode = sortMode;
	}

	public String getField() {
		return field;
	}

	public void setField(String field) {
		this.field = field;
	}

	public SortOrder getSortOrder() {
		return sortOrder;
	}

	public void setSortOrder(SortOrder sortOrder) {
		this.sortOrder = sortOrder;
	}

	public SortMode getSortMode() {
		return sortMode;
	}

	public void setSortMode(SortMode sortMode) {
		this.sortMode = sortMode;
	}

}

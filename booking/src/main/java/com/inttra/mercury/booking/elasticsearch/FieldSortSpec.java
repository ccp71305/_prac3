package com.inttra.mercury.booking.elasticsearch;

import java.util.Arrays;
import java.util.stream.Collectors;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;

import io.swagger.converter.ModelConverterContext;
import io.swagger.models.Model;
import io.swagger.models.ModelImpl;
import io.swagger.models.properties.StringProperty;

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
	
	public static final Model getModel(ModelConverterContext context) {

		ModelImpl model = new ModelImpl();
		model.setName("FieldSortSpec");
		
		StringProperty field = new StringProperty();
		field.setDescription("Name of the field to sort on");
		model.addProperty("field", field);

		StringProperty sortOrder = new StringProperty();
		sortOrder.setDescription("Direction of sort");
		sortOrder.setEnum(Arrays.stream(SortOrder.values()).map(String::valueOf).collect(Collectors.toList()));
		model.addProperty("sortOrder", sortOrder);
		
		return model;

	}
	


}

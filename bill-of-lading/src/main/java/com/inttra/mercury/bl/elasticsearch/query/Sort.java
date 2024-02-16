package com.inttra.mercury.bl.elasticsearch.query;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.inttra.mercury.util.CollectionSupport;

import java.util.ArrayList;
import java.util.List;

@JsonSerialize(using = SortSerializer.class)
public class Sort {

	private List<FieldSortSpec> fieldSortSpecs = new ArrayList<FieldSortSpec>();
	
	private ScriptSortSpec scriptSortSpec;

	public Sort() {
		super();
	}
	
	public Sort(ScriptSortSpec scriptSortSpec) {
		this.scriptSortSpec = scriptSortSpec;
	}
	
	public Sort(FieldSortSpec... sortSpecs) {
		this.fieldSortSpecs = CollectionSupport.list(sortSpecs);
	}
	
	public Sort(List<FieldSortSpec> fieldSortSpecs) {
		this.fieldSortSpecs = fieldSortSpecs;
	}

	public List<FieldSortSpec> getFieldSortSpecs() {
		return fieldSortSpecs;
	}

	public void setFieldSortSpecs(List<FieldSortSpec> sortSpecs) {
		this.fieldSortSpecs = sortSpecs;
	}

	public ScriptSortSpec getScriptSortSpec() {
		return scriptSortSpec;
	}

	public void setScriptSortSpec(ScriptSortSpec scriptSortSpec) {
		this.scriptSortSpec = scriptSortSpec;
	}
	
}

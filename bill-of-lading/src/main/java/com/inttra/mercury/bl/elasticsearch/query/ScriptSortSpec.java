package com.inttra.mercury.bl.elasticsearch.query;

public class ScriptSortSpec {
	
	private String type;
	
	private SortOrder order;
	
	private Script script;

	public ScriptSortSpec() {
		super();
	}

	public ScriptSortSpec(String type, Script script, SortOrder sortOrder) {
		this.type = type;
		this.script = script;
		this.order = sortOrder;
	}
	
	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}

	public SortOrder getOrder() {
		return order;
	}

	public void setOrder(SortOrder sortOrder) {
		this.order = sortOrder;
	}

	public Script getScript() {
		return script;
	}

	public void setScript(Script script) {
		this.script = script;
	}

}

package com.inttra.mercury.booking.elasticsearch;

public class 	UpdateByQuery {

	private Script script;
	
	private CompositeQuery query;

	public Script getScript() {
		return script;
	}

	public void setScript(Script script) {
		this.script = script;
	}

	public CompositeQuery getQuery() {
		return query;
	}

	public void setQuery(CompositeQuery query) {
		this.query = query;
	}

}

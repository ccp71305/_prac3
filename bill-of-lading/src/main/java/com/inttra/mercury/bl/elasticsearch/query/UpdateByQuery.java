package com.inttra.mercury.bl.elasticsearch.query;

import com.inttra.mercury.bl.elasticsearch.query.CompositeQuery;
import com.inttra.mercury.bl.elasticsearch.query.Script;

public class UpdateByQuery {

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

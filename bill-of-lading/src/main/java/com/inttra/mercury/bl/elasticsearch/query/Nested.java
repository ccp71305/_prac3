package com.inttra.mercury.bl.elasticsearch.query;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;

@JsonSerialize(using = NestedSerializer.class)
@SuppressWarnings("rawtypes")
public class Nested implements QueryComponent {

	private String path;
	
	private String score_mode;
	
	private CompositeQuery query;
	
	public Nested() {
		super();
	}
	
	public Nested(String path, String score_mode, CompositeQuery query) {
		this.path = path;
		this.score_mode = score_mode;
		this.query = query;
	}
	
	public Nested(String path, CompositeQuery query) {
		this.path = path;
		this.query = query;
	}

	public String getPath() {
		return path;
	}

	public void setPath(String path) {
		this.path = path;
	}

	public String getScore_mode() {
		return score_mode;
	}

	public void setScore_mode(String score_mode) {
		this.score_mode = score_mode;
	}

	public CompositeQuery getQuery() {
		return query;
	}

	public void setQuery(CompositeQuery query) {
		this.query = query;
	}
	
}

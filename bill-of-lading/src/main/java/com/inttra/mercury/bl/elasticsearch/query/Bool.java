package com.inttra.mercury.bl.elasticsearch.query;

import java.util.List;

public class Bool {

	private List<QueryComponent<?>> must;
	
	private List<QueryComponent<?>> should;
	
	private Filter filter;
	
	private List<QueryComponent<?>> must_not;

	public Bool() {
		super();
	}
	
	public Bool(List<QueryComponent<?>> must, List<QueryComponent<?>> should, Filter filter) {
		this(must, should, filter, null);
	}

	public Bool(List<QueryComponent<?>> must, List<QueryComponent<?>> should, Filter filter, List<QueryComponent<?>> must_not) {
		this.must = must;
		this.should = should;
		this.filter = filter;
		this.must_not = must_not;
	}
	
	
	public List<QueryComponent<?>> getMust() {
		return must;
	}

	public void setMust(List<QueryComponent<?>> must) {
		this.must = must;
	}
	
	public List<QueryComponent<?>> getShould() {
		return should;
	}

	public void setShould(List<QueryComponent<?>> should) {
		this.should = should;
	};

	public Filter getFilter() {
		return filter;
	}

	public void setFilter(Filter filter) {
		this.filter = filter;
	}

	public List<QueryComponent<?>> getMust_not() {
		return must_not;
	}

	public void setMust_not(List<QueryComponent<?>> must_not) {
		this.must_not = must_not;
	}
	
}

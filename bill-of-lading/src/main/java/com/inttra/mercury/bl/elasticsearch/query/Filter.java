package com.inttra.mercury.bl.elasticsearch.query;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Filter {

	private GeoDistance geo_distance;
	
	private Map<String, List<?>> terms;
	
	public Filter() {
		super();
	}
	
	public Filter(GeoDistance geo_distance) {
		this.geo_distance = geo_distance;
	}
	
	public Filter(Map<String, List<?>> terms) {
		this.terms = terms;
	}
	
	public Filter(String key, List<?> values) {
		terms = new HashMap<String, List<?>>();
		terms.put(key, values);
	}
	
	public GeoDistance getGeo_distance() {
		return geo_distance;
	}

	public void setGeo_distance(GeoDistance geo_distance) {
		this.geo_distance = geo_distance;
	}

	public Map<String, List<?>> getTerms() {
		return terms;
	}

	public void setTerms(Map<String, List<?>> terms) {
		this.terms = terms;
	}
	
}

package com.inttra.mercury.bl.elasticsearch.query;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;

@JsonSerialize(using = GeoDistanceSerializer.class)
public class GeoDistance {
	
	private String field;
	
	private Coordinates coordinates;
	
	private String distance;
	
	public GeoDistance() { 
		super();
	}
	
	public GeoDistance(String field, Coordinates coordinates, String distance) {
		this.field = field;
		this.coordinates = coordinates;
		this.distance = distance;
	}

	public String getField() {
		return field;
	}

	public void setField(String field) {
		this.field = field;
	}

	public Coordinates getCoordinates() {
		return coordinates;
	}

	public void setCoordinates(Coordinates coordinates) {
		this.coordinates = coordinates;
	}

	public String getDistance() {
		return distance;
	}

	public void setDistance(String distance) {
		this.distance = distance;
	}
	
	

}

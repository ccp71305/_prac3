package com.inttra.mercury.booking.elasticsearch;

import com.fasterxml.jackson.annotation.JsonIgnore;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public abstract class Aggregation {

	private String field;
	
	@JsonIgnore
	public abstract String getAggregationType();

}

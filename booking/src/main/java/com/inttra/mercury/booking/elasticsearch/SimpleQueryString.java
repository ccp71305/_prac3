package com.inttra.mercury.booking.elasticsearch;

import java.util.List;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonSerialize(using = SimpleQueryStringSerializer.class)
public class SimpleQueryString implements QueryComponent<String> {

	private String query;
	
	private List<String> fields;
	
}

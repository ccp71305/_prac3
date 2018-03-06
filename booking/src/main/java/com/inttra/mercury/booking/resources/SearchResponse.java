package com.inttra.mercury.booking.resources;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonSerialize(using = SearchResponseSerializer.class)
@ApiModel
public class SearchResponse {

	@ApiModelProperty(value = "Results start at this (zero-based) offset")
	private long from = 0;
	
	@ApiModelProperty(value = "Total number of results found")
	private long total = 0;
	
	@ApiModelProperty(value = "Number of results returned")
	private long size = 0;
	
	private String results;

}

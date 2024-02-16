package com.inttra.mercury.bl.elasticsearch.query;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonSerialize(using = SearchResponseSerializer.class)
public class SearchResponse {

	private long from = 0;
	
	private long total = 0;
	
	private long size = 1000;
	
	private SearchResultSummary summary;
	
	private String results;

}

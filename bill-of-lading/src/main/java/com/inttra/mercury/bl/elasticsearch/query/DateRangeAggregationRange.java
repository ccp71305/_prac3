package com.inttra.mercury.bl.elasticsearch.query;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DateRangeAggregationRange {

	private String key;
	
	private String from;
	
	private String to;
	
}

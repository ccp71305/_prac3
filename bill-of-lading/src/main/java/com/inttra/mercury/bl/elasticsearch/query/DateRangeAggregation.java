package com.inttra.mercury.bl.elasticsearch.query;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
public class DateRangeAggregation extends Aggregation {

	private List<DateRangeAggregationRange> ranges = new ArrayList<DateRangeAggregationRange>();
	
	public DateRangeAggregation(String field, List<DateRangeAggregationRange> ranges) {
		super(field);
		this.ranges = ranges;
	}
	
	@Override
	public String getAggregationType() {
		return "date_range";
	}
}

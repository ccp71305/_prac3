package com.inttra.mercury.booking.elasticsearch;

import java.util.ArrayList;
import java.util.List;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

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

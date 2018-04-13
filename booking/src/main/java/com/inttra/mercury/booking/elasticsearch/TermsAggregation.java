package com.inttra.mercury.booking.elasticsearch;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
public class TermsAggregation extends Aggregation {

	public TermsAggregation(String field) {
		super(field);
	}
	
	@Override
	public String getAggregationType() {
		return "terms";
	}
}

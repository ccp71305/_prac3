package com.inttra.mercury.bl.elasticsearch.query;

import com.inttra.mercury.bl.elasticsearch.query.Aggregation;
import com.inttra.mercury.bl.elasticsearch.query.Script;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
public class TermsAggregation extends Aggregation {
	
	private int size = 25;
	
	private Script script;
	
	public TermsAggregation(String field) {
		super(field);
	}
	
	@Override
	public String getAggregationType() {
		return "terms";
	}
}

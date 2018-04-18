package com.inttra.mercury.booking.resources;

import java.util.List;

import io.searchbox.core.search.aggregation.TermsAggregation.Entry;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SearchResultSummary {

	private List<Entry> carrierIdAndName;
	
	private List<Entry> state;
	
	private List<Entry> lastModifiedDateUtc;

}

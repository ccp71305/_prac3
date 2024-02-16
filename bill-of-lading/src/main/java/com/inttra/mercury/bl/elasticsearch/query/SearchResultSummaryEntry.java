package com.inttra.mercury.bl.elasticsearch.query;

import io.searchbox.core.search.aggregation.TermsAggregation.Entry;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class SearchResultSummaryEntry {

	private String name;
	
	private String key;
	
	private String keyAsString;
	
	private Long count;
	
	public SearchResultSummaryEntry(Entry entry) {
		this(entry, entry.getKey(), entry.getKeyAsString());
	}
	
	public SearchResultSummaryEntry(Entry entry, String key, String keyAsString) {
		this.name = entry.getName();
		this.key = key;
		this.keyAsString = keyAsString;
		this.count = entry.getCount();
	}
	
	public SearchResultSummaryEntry(String name, String key, String keyAsString, long count) {
		this.name = name;
		this.key = key;
		this.keyAsString = keyAsString;
		this.count = count;
	}
}

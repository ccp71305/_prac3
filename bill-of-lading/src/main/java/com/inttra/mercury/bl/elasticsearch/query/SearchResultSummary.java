package com.inttra.mercury.bl.elasticsearch.query;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SearchResultSummary {

	private List<SearchResultSummaryEntry> carrierId;
	
	private List<SearchResultSummaryEntry> state;
	
	private List<SearchResultSummaryEntry> lastModifiedDateUtc;
	
	private List<SearchResultSummaryEntry> createdBy;

}

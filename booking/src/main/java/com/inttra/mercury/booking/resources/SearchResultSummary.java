package com.inttra.mercury.booking.resources;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SearchResultSummary {

	private List<SearchResultSummaryEntry> carrierId;
	
	private List<SearchResultSummaryEntry> state;
	
	private List<SearchResultSummaryEntry> lastModifiedDateUtc;
	
	private List<SearchResultSummaryEntry> createdBy;

}

package com.inttra.mercury.booking.resources;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SearchFilters {

	private List<String> state;
	
	@Builder.Default
	private FilterMode stateMode = FilterMode.IN;
	
	private List<String> carrierId;
	
	@Builder.Default
	private FilterMode carrierIdMode = FilterMode.IN;
	
	private String lastModifiedDateUtc;
	
	private List<String> createdBy;
	
	@Builder.Default 
	private FilterMode createdByMode = FilterMode.IN;
	
}

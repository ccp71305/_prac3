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
	
	private List<String> carrierId;
	
	private String lastModifiedDateUtc;
	
	private List<String> createdBy;
	
}

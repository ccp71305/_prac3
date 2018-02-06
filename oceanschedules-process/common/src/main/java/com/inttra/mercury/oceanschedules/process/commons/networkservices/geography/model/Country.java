package com.inttra.mercury.oceanschedules.process.commons.networkservices.geography.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class Country {
	private Integer id;
	private String standardName;
	private List<CountryIdentifier> identifiers = new ArrayList<CountryIdentifier>();
	private String status;
}

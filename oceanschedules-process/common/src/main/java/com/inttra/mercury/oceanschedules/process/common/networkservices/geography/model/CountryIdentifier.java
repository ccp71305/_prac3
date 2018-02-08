package com.inttra.mercury.oceanschedules.process.common.networkservices.geography.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class CountryIdentifier {
	private Integer id;
	private String value;
	private CountryIdentifierType type;
}

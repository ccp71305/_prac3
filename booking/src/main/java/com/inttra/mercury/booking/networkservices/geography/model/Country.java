package com.inttra.mercury.booking.networkservices.geography.model;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class Country {
	private Integer id;
	private String standardName;
	private List<CountryIdentifier> identifiers = new ArrayList<CountryIdentifier>();
	private String status;
}

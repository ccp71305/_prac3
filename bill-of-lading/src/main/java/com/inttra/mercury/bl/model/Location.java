package com.inttra.mercury.bl.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@DynamoDBDocument
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class Location {
	private String city;

	private String identifierType;

	private String identifierValue;

	private String subdivision;

	private String countryCodeType;

	private String countryCodeValue;

	private String countryName;

	public Location clone() {
		Location originLocation = new Location();
		originLocation.setCity(this.getCity());
		originLocation.setCountryCodeType(this.getCountryCodeType());
		originLocation.setCountryCodeValue(this.getCountryCodeValue());
		originLocation.setCountryName(this.getCountryName());
		originLocation.setIdentifierType(this.getIdentifierType());
		originLocation.setIdentifierValue(this.getIdentifierValue());
		originLocation.setSubdivision(this.getSubdivision());
		return originLocation;
	}
}

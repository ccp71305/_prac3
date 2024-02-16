package com.inttra.mercury.bl.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@DynamoDBDocument
public class Location {
	private String city;

	private String identifierType;

	private String identifierValue;

	private String subdivision;

	private String countryCodeType;

	private String countryCodeValue;

	private String countryName;
}

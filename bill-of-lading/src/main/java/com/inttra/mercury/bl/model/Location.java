package com.inttra.mercury.bl.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@DynamoDBDocument
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class Location implements Cloneable {
	private String city;

	private String identifierType;

	private String identifierValue;

	private String subdivision;

	private String countryCodeType;

	private String countryCodeValue;

	private String countryName;
}

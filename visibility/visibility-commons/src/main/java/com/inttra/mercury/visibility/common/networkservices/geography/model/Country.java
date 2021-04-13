package com.inttra.mercury.visibility.common.networkservices.geography.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@Builder
@DynamoDBDocument
public class Country {
	private Integer id;
	private String standardName;
	private List<CountryIdentifier> identifiers = new ArrayList<CountryIdentifier>();
	private String status;
}

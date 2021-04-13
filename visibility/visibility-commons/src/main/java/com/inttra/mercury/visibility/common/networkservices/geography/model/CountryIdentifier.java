package com.inttra.mercury.visibility.common.networkservices.geography.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@Builder
@DynamoDBDocument
public class CountryIdentifier {
	private Integer id;
	private String value;
	@DynamoDBTypeConvertedEnum
	private CountryIdentifierType type;
}

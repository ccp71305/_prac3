package com.inttra.mercury.booking.model;

import java.time.LocalDate;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverted;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;
import com.inttra.mercury.booking.dynamodb.LocalDateTypeConverter;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@DynamoDBDocument
public class GoodsReference {

	@DynamoDBTypeConvertedEnum
	private GoodsReferenceType type;
	
	private String value;
	
	@DynamoDBTypeConverted(converter = LocalDateTypeConverter.class)
	private LocalDate issueDate;
	
	@DynamoDBTypeConverted(converter = LocalDateTypeConverter.class)
	private LocalDate expiryDate;
	
}

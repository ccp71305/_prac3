package com.inttra.mercury.booking.model.INTTRACommon.Artifacts;

import java.time.LocalDate;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverted;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;
import com.inttra.mercury.booking.dynamodb.LocalDateTypeConverter;

import com.inttra.mercury.booking.model.Common.Types.DateFormat;
import com.inttra.mercury.booking.model.INTTRACommon.Types.GoodsReferenceType;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@DynamoDBDocument
public class GoodsReference {

	@DynamoDBTypeConvertedEnum
	private GoodsReferenceType type;

	@DynamoDBTypeConvertedEnum
	private DateFormat dateFormat;

	private String value;
	

	private String issueDate;
	

	private String expiryDate;
	
}

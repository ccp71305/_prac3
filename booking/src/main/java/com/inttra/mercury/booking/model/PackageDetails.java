package com.inttra.mercury.booking.model;

import java.util.ArrayList;
import java.util.List;

import javax.measure.Quantity;
import javax.measure.quantity.Mass;
import javax.measure.quantity.Volume;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverted;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.inttra.mercury.booking.dynamodb.QuantityDeserializer;
import com.inttra.mercury.booking.dynamodb.QuantitySerializer;
import com.inttra.mercury.booking.dynamodb.QuantityTypeConverter;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@DynamoDBDocument
public class PackageDetails {
	
	private int count;
	
	@DynamoDBTypeConvertedEnum
	private PackageType type;
	
	private String goodsDescription;

	private String wcoClassification;
	
	private String scheduleBClassification;
	
	@DynamoDBTypeConverted(converter = QuantityTypeConverter.class)
	@JsonSerialize(using = QuantitySerializer.class)
	@JsonDeserialize(using = QuantityDeserializer.class)
	private Quantity<Mass> goodsGrossWeight;
	
	@DynamoDBTypeConverted(converter = QuantityTypeConverter.class)
	private Quantity<Volume> goodsGrossVolume;
	
	private List<GoodsReference> goodsReferences = new ArrayList<GoodsReference>();

	public void addGoodsReference(GoodsReference goodsReference) {
		goodsReferences.add(goodsReference);
	}
	
}

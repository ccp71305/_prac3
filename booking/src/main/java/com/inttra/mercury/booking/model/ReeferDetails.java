package com.inttra.mercury.booking.model;

import javax.measure.Quantity;
import javax.measure.quantity.Dimensionless;
import javax.measure.quantity.Temperature;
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
public class ReeferDetails {

	@DynamoDBTypeConverted(converter = QuantityTypeConverter.class)
	@JsonSerialize(using = QuantitySerializer.class)
	@JsonDeserialize(using = QuantityDeserializer.class)
	private Quantity<Temperature> temperature;
	
	@DynamoDBTypeConvertedEnum
	private VentSettingType ventSetting;
	
	@DynamoDBTypeConverted(converter = QuantityTypeConverter.class)
	private Quantity<Volume> airFlow;
	
	private Boolean humidificationRequested;
	
	@DynamoDBTypeConverted(converter = QuantityTypeConverter.class)
	@JsonSerialize(using = QuantitySerializer.class)
	@JsonDeserialize(using = QuantityDeserializer.class)
	private Quantity<Dimensionless> humidityPercentage;
	
	private Boolean gensetRequested;
	
	private Boolean controlledAtmosphereRequested;
	
	private ControlledAtmosphere controlledAtmosphere;
	
	private String temperatureControlInstructions;
	
}

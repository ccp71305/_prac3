package com.inttra.mercury.booking.model;

import java.util.HashSet;
import java.util.Set;

import javax.validation.constraints.NotNull;

import org.hibernate.validator.constraints.NotEmpty;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBAttribute;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;
import com.inttra.mercury.util.CollectionSupport;

import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.Singular;

/**
 * Conditions for activating a CarrierRule.
 */
@Data
@NoArgsConstructor
@DynamoDBDocument
@Builder
public class Condition {

	@NotNull
	@DynamoDBTypeConvertedEnum
	@DynamoDBAttribute
	private ConditionTarget target;
	
	@NotNull
	@DynamoDBTypeConvertedEnum
	@DynamoDBAttribute
	private ConditionOperator operator;
	
	@NotNull
	@NotEmpty
	@DynamoDBAttribute
	@Singular
	private Set<String> values = new HashSet<String>();
	
	public Condition(ConditionTarget target, String value) {
		this(target, ConditionOperator.IN, CollectionSupport.set(value));
	}
	
	public Condition(ConditionTarget target, ConditionOperator operator, Set<String> values) {
		this.target = target;
		this.operator = operator;
		this.values = values;
	}
	
}

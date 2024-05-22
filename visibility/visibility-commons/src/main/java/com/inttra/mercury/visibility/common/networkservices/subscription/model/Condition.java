package com.inttra.mercury.visibility.common.networkservices.subscription.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBAttribute;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;
import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.NotEmpty;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@DynamoDBDocument
@JsonInclude(JsonInclude.Include.NON_NULL)
@Builder
public class Condition {

    @NotNull
    @DynamoDBTypeConvertedEnum
    @DynamoDBAttribute
    private TargetType targetType;

    @NotNull
    @DynamoDBTypeConvertedEnum
    @DynamoDBAttribute
    private Operator operator;

    @NotNull
    @DynamoDBTypeConvertedEnum
    @DynamoDBAttribute
    private ValueType valueType;


    @NotEmpty
    @DynamoDBAttribute(attributeName = "values")
    private List<String> values;

}

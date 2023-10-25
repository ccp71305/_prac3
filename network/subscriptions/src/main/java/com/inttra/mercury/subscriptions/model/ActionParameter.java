package com.inttra.mercury.subscriptions.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBAttribute;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotNull;

/**
 * Additional parameters needed for an action will be a part of Action Parameters
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@DynamoDBDocument
@JsonInclude(JsonInclude.Include.NON_NULL)
@Builder
public class ActionParameter {

    @NotNull
    @DynamoDBTypeConvertedEnum
    @DynamoDBAttribute
    private ActionParameterType actionParameterType;

    @NotNull
    @DynamoDBAttribute
    private String name;

    @NotNull
    @DynamoDBAttribute
    private String value;
}

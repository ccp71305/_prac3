package com.inttra.mercury.subscriptions.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBAttribute;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.util.List;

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
    @DynamoDBAttribute
    private String id;

    @NotNull
    @DynamoDBAttribute
    private String url;

    @DynamoDBAttribute
    private List<Header> headersList;
}

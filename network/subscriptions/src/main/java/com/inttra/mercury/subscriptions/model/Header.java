package com.inttra.mercury.subscriptions.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBAttribute;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;

@Data
@AllArgsConstructor
@NoArgsConstructor
@DynamoDBDocument
@JsonInclude(JsonInclude.Include.NON_NULL)
@Builder
public class Header {

    @NotNull
    @DynamoDBAttribute
    private String headerName;

    @NotNull
    @DynamoDBAttribute
    private String headerValue;

    @NotNull
    @DynamoDBAttribute
    private Boolean secure;
}

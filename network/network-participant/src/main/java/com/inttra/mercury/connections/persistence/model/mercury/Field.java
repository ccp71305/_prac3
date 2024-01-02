package com.inttra.mercury.connections.persistence.model.mercury;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBAttribute;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@DynamoDBDocument
public class Field {

    @DynamoDBAttribute
    @NotBlank
    private String name;

    @DynamoDBAttribute
    @NotBlank
    private String displayName;

    @DynamoDBAttribute
    private String oldValue;

    @DynamoDBAttribute
    private String newValue;
}

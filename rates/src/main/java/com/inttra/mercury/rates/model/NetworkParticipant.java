package com.inttra.mercury.rates.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBAttribute;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@DynamoDBDocument
public class NetworkParticipant {

    @JsonProperty(value="Name")
    @DynamoDBAttribute(attributeName = "name")
    private String name;

    @JsonProperty(value="InttraCompanyId")
    @DynamoDBAttribute(attributeName = "inttraCompanyId")
    private Integer inttraCompanyId;

    @NotNull
    @JsonProperty(value="Alias")
    @DynamoDBAttribute(attributeName = "alias")
    private String alias;

    @JsonProperty(value="Scac")
    @DynamoDBAttribute(attributeName = "scac")
    private String scac;

}

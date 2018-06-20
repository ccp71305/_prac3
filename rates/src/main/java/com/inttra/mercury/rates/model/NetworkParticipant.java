package com.inttra.mercury.rates.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBAttribute;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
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

    @DynamoDBAttribute(attributeName = "name")
    private String name;

    @DynamoDBAttribute(attributeName = "inttraCompanyId")
    private Integer inttraCompanyId;

    @NotNull
    @DynamoDBAttribute(attributeName = "alias")
    private String alias;

    @DynamoDBAttribute(attributeName = "scac")
    private String scac;

}

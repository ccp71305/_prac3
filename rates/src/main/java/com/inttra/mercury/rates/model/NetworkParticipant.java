package com.inttra.mercury.rates.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBAttribute;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


import javax.validation.constraints.NotNull;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class NetworkParticipant {

    @DynamoDBAttribute(attributeName = "name")
    private String name;

    @DynamoDBAttribute(attributeName = "id")
    private Integer id;

    @NotNull
    @DynamoDBAttribute(attributeName = "alias")
    private String alias;

    @DynamoDBAttribute(attributeName = "scac")
    private String scac;

}

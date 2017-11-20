package com.inttra.mercury.cam.contract.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIndexHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTable;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBVersionAttribute;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.cam.core.model.Versioned;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@DynamoDBTable(tableName = "CAM_CONTRACT_ASSOCIATION")
@EqualsAndHashCode(of = {"contractId", "forecastId", "supplyId"})
public class ContractAssociation implements Versioned {

    @DynamoDBHashKey(attributeName = "uniqueId")
    private String uniqueId;

    @DynamoDBIndexHashKey(attributeName = "contractId", globalSecondaryIndexName = "contractId-index")
    private String contractId;

    @DynamoDBIndexHashKey(attributeName = "forecastId", globalSecondaryIndexName = "forecastId-index")
    private String forecastId;

    @DynamoDBIndexHashKey(attributeName = "supplyId", globalSecondaryIndexName = "supplyId-index")
    private String supplyId;

    @DynamoDBVersionAttribute
    private Integer version;
}

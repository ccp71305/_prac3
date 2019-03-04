package com.inttra.mercury.rates.api.infrastructure.persistence.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTable;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBVersionAttribute;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@DynamoDBTable(tableName = "search_history")
public class SearchHistoryDynamoDB {
    @DynamoDBHashKey
    private String hashKey;

    private Integer globalParticipantId;
    private Integer userId;

    @DynamoDBVersionAttribute
    private Integer version;

    private List<SearchHistoryQueryDynamoDB> queries;
}

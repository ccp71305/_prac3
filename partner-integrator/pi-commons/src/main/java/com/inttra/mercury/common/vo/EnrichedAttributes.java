package com.inttra.mercury.common.vo;


import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@DynamoDBDocument
public class EnrichedAttributes {
    private List<String> transactionPartyList = new ArrayList<>();
    private String eventCode;
    private List<String> transactionPartyWithout4FList = new ArrayList<>();
}

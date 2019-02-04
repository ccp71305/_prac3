package com.inttra.mercury.rates.commons.domain.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder(toBuilder = true)
@AllArgsConstructor
@NoArgsConstructor
@DynamoDBDocument
public class Customer {
    private String name;
    private Integer inttraCompanyId;
    private String alias;
}

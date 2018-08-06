package com.inttra.mercury.rates.domain.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@DynamoDBDocument
public class RateOwner {
    private Integer id;
    private Integer globalParentId;
    private String name;
    private Integer inttraCompanyId;
    private String alias;
}

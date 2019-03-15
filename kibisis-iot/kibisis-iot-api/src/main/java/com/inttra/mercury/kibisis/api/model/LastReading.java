package com.inttra.mercury.kibisis.api.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@DynamoDBDocument
public class LastReading {
    private Long time;
    private Double lat;
    private Double lng;
    private Integer vbatt;
}

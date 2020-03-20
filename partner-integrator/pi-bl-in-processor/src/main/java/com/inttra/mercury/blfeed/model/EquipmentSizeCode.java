package com.inttra.mercury.blfeed.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@DynamoDBDocument
@Builder
public class EquipmentSizeCode {
    private String sizeCodeType;

    private String sizeCodeValue;

    private String sizeCodeDescription;

}

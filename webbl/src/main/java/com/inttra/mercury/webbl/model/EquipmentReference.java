package com.inttra.mercury.webbl.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.inttra.mercury.webbl.model.types.EquipmentReferenceType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@DynamoDBDocument
@AllArgsConstructor
public class EquipmentReference {
    private EquipmentReferenceType equipmentReferenceType;

    private String equipmentReferenceValue;

}
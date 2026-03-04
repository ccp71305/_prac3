package com.inttra.mercury.webbl.model;

import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import com.inttra.mercury.webbl.model.types.EquipmentReferenceType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@DynamoDbBean
@AllArgsConstructor
public class EquipmentReference {
    private EquipmentReferenceType equipmentReferenceType;

    private String equipmentReferenceValue;

}
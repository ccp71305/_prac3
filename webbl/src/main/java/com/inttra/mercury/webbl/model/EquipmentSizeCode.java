package com.inttra.mercury.webbl.model;

import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@DynamoDbBean
@Builder
public class EquipmentSizeCode {
    private String sizeCodeType;

    private String sizeCodeValue;

    private String sizeCodeDescription;

}

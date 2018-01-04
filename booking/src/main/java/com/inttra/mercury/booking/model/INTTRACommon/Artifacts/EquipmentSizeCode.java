package com.inttra.mercury.booking.model.INTTRACommon.Artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.inttra.mercury.booking.model.INTTRACommon.Types.EquipmentSizeCodeType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonPropertyOrder({"sizeCodeType","sizeCodeValue","sizeCodeDescription"})
@DynamoDBDocument
public class EquipmentSizeCode {
    private EquipmentSizeCodeType sizeCodeType;

    private BigDecimal sizeCodeValue;

    private String sizeCodeDescription;
}

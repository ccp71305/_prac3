package com.inttra.mercury.booking.model.INTTRACommon.Artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.inttra.mercury.booking.model.INTTRACommon.Types.EquipmentSizeCodeType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Arrays;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonPropertyOrder({"sizeCodeType", "sizeCodeValue", "sizeCodeDescription"})
@DynamoDBDocument
@Builder
public class EquipmentSizeCode {
    private String sizeCodeType;

    private String sizeCodeValue;

    private String sizeCodeDescription;

    public EquipmentSizeCodeType getSizeCodeType() {
        return Arrays.stream(EquipmentSizeCodeType.values())
                .filter(value -> value.toString().equalsIgnoreCase(this.sizeCodeType))
                .findFirst()
                .orElse(null);
    }

}

package com.inttra.mercury.booking.model.INTTRACommon.Artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.inttra.mercury.booking.model.INTTRACommon.Types.EquipmentReferenceType;
import com.inttra.mercury.booking.util.EnumValidator;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Arrays;

@Data
@NoArgsConstructor
@DynamoDBDocument
@AllArgsConstructor
@JsonPropertyOrder({"equipmentReferenceType", "equipmentReferenceValue"})
public class EquipmentReference {
    public static final String ERROR_999990 = "999990";
    public static final String ERROR_555555 = "555555";

    @JsonProperty
    @EnumValidator(enumType = EquipmentReferenceType.class, message = ERROR_555555)
    private String equipmentReferenceType;

    private String equipmentReferenceValue;

    @JsonIgnore
    public EquipmentReferenceType getReferenceType() {
        return Arrays.stream(EquipmentReferenceType.values())
                .filter(value -> value.toString().equalsIgnoreCase(this.equipmentReferenceType))
                .findFirst()
                .orElse(null);
    }
}

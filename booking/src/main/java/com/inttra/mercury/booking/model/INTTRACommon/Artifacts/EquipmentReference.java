package com.inttra.mercury.booking.model.INTTRACommon.Artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.inttra.mercury.booking.model.INTTRACommon.Types.EquipmentReferenceType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.Valid;
import javax.validation.constraints.Size;
import java.util.Arrays;

@Data
@NoArgsConstructor
@DynamoDBDocument
@AllArgsConstructor
@JsonPropertyOrder({"equipmentReferenceType", "equipmentReferenceValue"})
public class EquipmentReference {
    public static final String ERROR_999990 = "999990";

    private String equipmentReferenceType;

    @Valid
    @Size(max = 35, message = ERROR_999990)
    private String equipmentReferenceValue;

    @JsonIgnore
    public EquipmentReferenceType getReferenceType() {
        return Arrays.stream(EquipmentReferenceType.values())
                .filter(value -> value.toString().equalsIgnoreCase(this.equipmentReferenceType))
                .findFirst()
                .orElse(null);
    }
}

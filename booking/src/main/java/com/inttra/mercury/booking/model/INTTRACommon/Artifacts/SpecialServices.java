package com.inttra.mercury.booking.model.INTTRACommon.Artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.inttra.mercury.booking.model.INTTRACommon.Types.StowageType;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Arrays;

@Data
@NoArgsConstructor
@DynamoDBDocument
public class SpecialServices {

    private String stowage;

    private Boolean foodGradeEquipmentRequested;

    private Boolean fumigationRequested;

    private Boolean garmentOnHangersRequested;

    private Boolean heavyWeightTestedRequested;

    private Boolean sweptEquipmentRequested;

    private Boolean cleanEquipmentRequested;

    private Boolean equipmentSubstituted;

    private boolean isSmartContainer;

    @JsonIgnore
    public StowageType getStowageType() {
        return Arrays.stream(StowageType.values())
                .filter(value -> value.toString().equalsIgnoreCase(this.stowage))
                .findFirst()
                .orElse(null);
    }
}

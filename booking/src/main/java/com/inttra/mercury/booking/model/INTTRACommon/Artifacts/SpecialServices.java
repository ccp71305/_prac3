package com.inttra.mercury.booking.model.INTTRACommon.Artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.inttra.mercury.booking.model.INTTRACommon.Types.StowageType;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@DynamoDBDocument
public class SpecialServices {

    private StowageType stowage;

    private Boolean foodGradeEquipmentRequested;

    private Boolean fumigationRequested;

    private Boolean garmentOnHangersRequested;

    private Boolean heavyWeightTestedRequested;

    private Boolean sweptEquipmentRequested;

    private Boolean cleanEquipmentRequested;

    private Boolean equipmentSubstituted;
}

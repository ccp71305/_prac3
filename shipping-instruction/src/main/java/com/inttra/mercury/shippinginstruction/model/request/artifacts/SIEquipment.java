package com.inttra.mercury.shippinginstruction.model.request.artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;
import com.inttra.mercury.shippinginstruction.model.INTTRACommon.Artifacts.EquipmentSize;
import com.inttra.mercury.shippinginstruction.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.shippinginstruction.model.INTTRACommon.Artifacts.Measurement;
import com.inttra.mercury.shippinginstruction.model.INTTRACommon.Types.VolumeUomType;
import com.inttra.mercury.shippinginstruction.model.INTTRACommon.Types.WeightUomType;
import com.inttra.mercury.shippinginstruction.model.request.types.SIContainerSupplierType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.Valid;
import java.util.List;

@Data
@NoArgsConstructor
@DynamoDBDocument
@Builder
@AllArgsConstructor
public class SIEquipment {
    private String equipmentIdentifier;

    @Valid
    private EquipmentSize equipmentSizeType;

    @DynamoDBTypeConvertedEnum
    private SIContainerSupplierType containerSupplier;

    @Valid
    private Measurement<WeightUomType> tareWeight;

    @Valid
    private Measurement<WeightUomType> grossWeight;

    @Valid
    private Measurement<VolumeUomType> grossVolume;

    @Valid
    private List<SIReference> references;

    @Valid
    private List<SISeal> seals;

    @Valid
    private List<Location> locations;

    private List<String> comments;

    @Valid
    private SIReeferDetail reeferDetail;
}

package com.inttra.mercury.shippinginstruction.model.request.artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.inttra.mercury.shippinginstruction.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.shippinginstruction.model.INTTRACommon.Artifacts.Measurement;
import com.inttra.mercury.shippinginstruction.model.INTTRACommon.Types.VolumeUomType;
import com.inttra.mercury.shippinginstruction.model.INTTRACommon.Types.WeightUomType;
import com.inttra.mercury.shippinginstruction.model.request.types.SIContainerSupplierType;
import com.inttra.mercury.shippinginstruction.model.request.types.SISealType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@DynamoDBDocument
@Builder
@AllArgsConstructor
public class SIContainer {
    private String containerNumber;
    //TODO: Consider using enum
    private String containerType;
    private String containerTypeDescription;
    private SIContainerSupplierType containerSupplier;
    private Measurement<WeightUomType> tareWeight;
    private Measurement<WeightUomType> grossWeight;
    private Measurement<VolumeUomType> grossVolume;
    private List<SIReference> references = new ArrayList<>();
    private List<SISealType> seals = new ArrayList<>();
    private List<Location> locations = new ArrayList<>();
    private List<SIComment> comments = new ArrayList<>();
    private SIReeferDetail reeferDetail;
}

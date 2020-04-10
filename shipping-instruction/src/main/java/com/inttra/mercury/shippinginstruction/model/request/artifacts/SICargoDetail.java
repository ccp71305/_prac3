package com.inttra.mercury.shippinginstruction.model.request.artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.inttra.mercury.shippinginstruction.model.INTTRACommon.Artifacts.CargoClassification;
import com.inttra.mercury.shippinginstruction.model.INTTRACommon.Artifacts.Measurement;
import com.inttra.mercury.shippinginstruction.model.INTTRACommon.Types.VolumeUomType;
import com.inttra.mercury.shippinginstruction.model.INTTRACommon.Types.WeightUomType;
import com.inttra.mercury.shippinginstruction.model.request.types.SIExportDeclarationType;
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
public class SICargoDetail {
    private Integer packageCount;
    // TODO: may need to convert to an enum
    private String packageType;
    private String packageTypeDescription;
    private List<String> cargoDescription = new ArrayList<>();
    private List<CargoClassification> classifications = new ArrayList<>();
    private Measurement<WeightUomType> grossWeight;
    private Measurement<VolumeUomType> grossVolume;
    private List<SIReference> references = new ArrayList<>();
    private List<String> marks = new ArrayList<>();
    private List<SICargoContainer> containers = new ArrayList<>();
    private List<SIHazardousCargoDetail> hazardousDetails = new ArrayList<>();
    private SIExportDeclarationType SIExportDeclarationType;
    private SIHouseBillDetail houseBillDetail;
    private List<SICargoDetail> innerCargoDetails = new ArrayList<>();
}

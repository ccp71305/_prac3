package com.inttra.mercury.shippinginstruction.model.Common;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;
import com.inttra.mercury.shippinginstruction.model.Common.Artifacts.WeightType;
import com.inttra.mercury.shippinginstruction.model.Common.Types.AirFlowType;
import com.inttra.mercury.shippinginstruction.model.Common.Types.EquipmentSupplierType;
import com.inttra.mercury.shippinginstruction.model.Common.Types.TemperatureType;
import com.inttra.mercury.shippinginstruction.model.Common.Types.WoodDeclarationType;
import com.inttra.mercury.shippinginstruction.model.INTTRACommon.Artifacts.EquipmentSize;
import com.inttra.mercury.shippinginstruction.model.INTTRACommon.Artifacts.Measurement;
import com.inttra.mercury.shippinginstruction.model.INTTRACommon.Types.VolumeUomType;
import com.inttra.mercury.shippinginstruction.model.INTTRACommon.Types.WeightUomType;
import com.inttra.mercury.shippinginstruction.model.request.artifacts.SIReeferDetail;
import com.inttra.mercury.shippinginstruction.model.request.artifacts.SIReference;
import com.inttra.mercury.shippinginstruction.model.request.artifacts.SISeal;
import com.inttra.mercury.shippinginstruction.model.request.types.SIContainerSupplierType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.Valid;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@DynamoDBDocument
@Builder
@AllArgsConstructor
public class Equipments {
    private String equipmentReference;
    private String equipmentSizeTypeCode;
    private String equipmentSizeTypeDescription;
    private EquipmentSupplierType equipmentSupplier = EquipmentSupplierType.CarrierSupplied;
    private String grossWeight;
    private WeightType grossWeightUOM;
    private String grossVolume;
    private VolumeUomType grossVolumeUOM;
    private String tareWeight;
    private WeightType tareWeightUOM;
    private String airFlow;
    private AirFlowType airFlowUOM;
    private Float temperature;
    private TemperatureType temperatureUOM;
    private List<String> temperatureControlInstructions = new ArrayList<String>();
    private Boolean nonActiveReefer;
    private List<String> carrierSealNumber = new ArrayList<String>();
    private List<String> shipperSealNumber = new ArrayList<String>();
    private List<String> customsSealNumber = new ArrayList<String>();
    private List<String> terminalOperatorSealNumber = new ArrayList<String>();
    private List<String> veterinarySealNumber = new ArrayList<String>();
    private String customsReleaseCode;
    private Location equipmentStuffingLocation;
    private List<String> equipmentComments = new ArrayList<String>();
    private WoodDeclarationType woodDeclaration;
}

package com.inttra.mercury.shippinginstruction.model.request.artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.inttra.mercury.shippinginstruction.model.Common.Artifacts.Contact;
import com.inttra.mercury.shippinginstruction.model.INTTRACommon.Artifacts.Measurement;
import com.inttra.mercury.shippinginstruction.model.INTTRACommon.Types.TemperatureUomType;
import com.inttra.mercury.shippinginstruction.model.request.types.SIHazardousPackingGroupCodeType;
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
public class SIHazardousCargoDetail {
    //TODO: might need to convert to an enum
    private String imoClassCode;
    private String imdgPageNumber;
    private SIHazardousPackingGroupCodeType packingGroupCode;
    private Integer undgNumber;
    private List<String> properShippingName = new ArrayList<>();
    private Measurement<TemperatureUomType> flashPointTemperature;
    private String emsNumber;
    private List<String> placardInformation = new ArrayList<>();
    private List<String> comments = new ArrayList<>();
    private List<Contact> contacts = new ArrayList<>();
}

package com.inttra.mercury.shippinginstruction.model.request.artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;
import com.inttra.mercury.shippinginstruction.model.Common.Artifacts.Contact;
import com.inttra.mercury.shippinginstruction.model.INTTRACommon.Artifacts.Measurement;
import com.inttra.mercury.shippinginstruction.model.INTTRACommon.Types.TemperatureUomType;
import com.inttra.mercury.shippinginstruction.model.request.types.SIHazardousPackingGroupCodeType;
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
public class SIHazardousGoodsDetail {
    private String imoClassCode;
    private String imdgPageNumber;

    @DynamoDBTypeConvertedEnum
    private SIHazardousPackingGroupCodeType packingGroupCode;

    private Integer undgNumber;
    private List<String> properShippingName = new ArrayList<>();

    @Valid
    private Measurement<TemperatureUomType> flashPointTemperature;

    private String emsNumber;
    private List<String> placardInformation;
    private List<String> comments;

    @Valid
    private List<Contact> contacts;
}

package com.inttra.mercury.blfeed.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.inttra.mercury.blfeed.model.types.DangerType;
import com.inttra.mercury.blfeed.model.types.TemperatureType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

//import com.inttra.mercury.blfeed.model.request.validation.CargoValidations;

@Data
@NoArgsConstructor
@DynamoDBDocument
@Builder
@AllArgsConstructor
public class DangerousGoods {
    private String imoClassCode;

    private String imoClassDescription;

    private String substanceNumber;

    private String undgNumber;

    private String shipmentFlashpoint;

    private TemperatureType shipmentFlashPointType;

    private DangerType packageDangerType;

    private String emsNumber;

    private String additionalInformation;

    private String hazardInformation;

    private String shippingName;

    private List<Contact> contacts;
}

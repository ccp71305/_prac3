package com.inttra.mercury.webbl.model;

import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import com.inttra.mercury.webbl.model.types.DangerType;
import com.inttra.mercury.webbl.model.types.TemperatureType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@DynamoDbBean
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

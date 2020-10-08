package com.inttra.mercury.shippinginstruction.model.Common.Artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.shippinginstruction.model.Common.Location;
import com.inttra.mercury.shippinginstruction.model.INTTRACommon.Types.MoveType;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@DynamoDBDocument
@JsonIgnoreProperties(ignoreUnknown = true)
public class Cargo {
    private String lineItemNumber;
    private Location packingLevel;
    private Location placeOfReceipt;
    private Location portOfLanding;
    private Location portOfDischarge;
    private Location placeOfCarrierDelivery;
    private String vessel;
    private  String imoNumber;
    private  String carrierSCAC;
}

package com.inttra.mercury.shippinginstruction.model.Common.Artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.shippinginstruction.model.Common.Location;
import com.inttra.mercury.shippinginstruction.model.INTTRACommon.Types.LocationIdentifierType;
import com.inttra.mercury.shippinginstruction.model.INTTRACommon.Types.MoveType;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@DynamoDBDocument
@JsonIgnoreProperties(ignoreUnknown = true)
public class TransportDetail {
    @ApiModelProperty(value = "Port, CY, Ramp to Port, CY, Ramp, Port, CY, Ramp to Door, Door to Port, CY, Ramp, Door to Door")
    private MoveType moveType;
    private Location originOfGoods;
    private Location placeOfReceipt;
    private Location portOfLoading;
    private Location portOfDischarge;
    private Location placeOfCarrierDelivery;
    private String vessel;
    private  String imoNumber;
    private  String voyageNumber;
    private  String carrierSCAC;
}

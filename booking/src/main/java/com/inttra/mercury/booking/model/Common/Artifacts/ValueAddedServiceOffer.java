package com.inttra.mercury.booking.model.Common.Artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIgnore;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Atmosphere;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.EquipmentReference;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.EquipmentSizeCode;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.OutOfGaugeDetails;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.SpecialServices;
import com.inttra.mercury.booking.model.INTTRACommon.Types.EquipmentSupplierType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.ServiceType;
import com.inttra.mercury.booking.util.StringListPattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.Valid;
import javax.validation.constraints.Size;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Data
@NoArgsConstructor
@AllArgsConstructor
@DynamoDBDocument
@Builder
public class ValueAddedServiceOffer {
    private String chargeCode;
    private String variantName;
    private String variantDescription;
    private String subscriptionMode;
    private Integer quantity;
    private String containerIsoCode;
    private String containerDescription;
    private String currencyCode;
    private Double totalAmount;
    private String productName;
}

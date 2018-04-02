package com.inttra.mercury.booking.model.Common.Artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.EquipmentReference;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.EquipmentSizeCode;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.OutOfGaugeDetails;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.SpecialServices;
import com.inttra.mercury.booking.model.INTTRACommon.Types.EquipmentSupplierType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.ServiceType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Data
@NoArgsConstructor
@DynamoDBDocument
@AllArgsConstructor
@Builder
public class Equipment {
    private Integer count;

    private Boolean identifierIsActual;

    private String identifierValue;

    private EquipmentSizeCode equipmentSizeCode;

    private String supplierType;

    private String serviceType;

    private Boolean fullIndicator;

    private Weight netWeight;

    private Volume netVolume;

    private List<EquipmentReference> references = new ArrayList<>();

    private List<String> comments = new ArrayList<>();

    private SpecialServices specialServices;

    private OutOfGaugeDetails equipmentOutOfGaugeDetails;

    private EquipmentHaulage haulage;

    @JsonIgnore
    public EquipmentSupplierType getSupplierType() {
        return Arrays.stream(EquipmentSupplierType.values())
                .filter(value -> value.toString().equalsIgnoreCase(this.supplierType))
                .findFirst()
                .orElse(null);
    }

    @JsonIgnore
    public ServiceType getServiceType() {
        return Arrays.stream(ServiceType.values())
                .filter(value -> value.toString().equalsIgnoreCase(this.serviceType))
                .findFirst()
                .orElse(null);
    }
}

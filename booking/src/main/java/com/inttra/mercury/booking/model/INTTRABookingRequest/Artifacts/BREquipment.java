package com.inttra.mercury.booking.model.INTTRABookingRequest.Artifacts;

import java.util.ArrayList;
import java.util.List;

import javax.validation.Valid;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;
import com.inttra.mercury.booking.model.Common.Artifacts.Volume;
import com.inttra.mercury.booking.model.Common.Artifacts.Weight;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.EquipmentReference;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.EquipmentSizeCode;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.OutOfGaugeDetails;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.ReeferDetails;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.SpecialServices;
import com.inttra.mercury.booking.model.INTTRACommon.Types.EquipmentSupplierType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.ServiceType;

import lombok.Data;
import lombok.NoArgsConstructor;



@Data
@NoArgsConstructor
@DynamoDBDocument
public class BREquipment {

    private Integer count;

    private Boolean identifierIsActual;

    private String identifierValue;

    @Valid
    private EquipmentSizeCode equipmentSizeCode;

    @DynamoDBTypeConvertedEnum 
    private EquipmentSupplierType supplierType;

    @DynamoDBTypeConvertedEnum 
    private ServiceType serviceType;

    private Boolean fullIndicator;

    @Valid
    private Weight netWeight;

    @Valid
    private Volume netVolume;

    @Valid
    private List<EquipmentReference> references = new ArrayList<EquipmentReference>();

    private List<String> commments = new ArrayList<String>();

    @Valid
    private ReeferDetails reeferDetails;

    @Valid
    private SpecialServices specialServices;

    @Valid
    private OutOfGaugeDetails equipmentOutOfGaugeDetails;

    private BREquipmentHaulage haulage;

    public void addReference(EquipmentReference reference) {
        if (this.references == null) {
            this.references = new ArrayList<EquipmentReference>();
        }
        references.add(reference);
    }

    public void addComment(String comment) {
        if (this.commments == null) {
            this.commments = new ArrayList<String>();
        }
        this.commments.add(comment);
    }
}

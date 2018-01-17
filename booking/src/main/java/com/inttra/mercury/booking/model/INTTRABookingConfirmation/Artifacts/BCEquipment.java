package com.inttra.mercury.booking.model.INTTRABookingConfirmation.Artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;
import com.inttra.mercury.booking.model.Common.Artifacts.Volume;
import com.inttra.mercury.booking.model.Common.Artifacts.Weight;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.EquipmentReference;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.EquipmentSizeCode;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.OutOfGaugeDetails;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.SpecialServices;
import com.inttra.mercury.booking.model.INTTRACommon.Types.EquipmentSupplierType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.ServiceType;
import java.util.ArrayList;
import java.util.List;
import lombok.Data;
import lombok.NoArgsConstructor;



@Data
@NoArgsConstructor
@DynamoDBDocument
public class BCEquipment {

    private Integer count;

    private List<BCEquipmentIdentifier> equipmentIdentifiers = new ArrayList<BCEquipmentIdentifier>();

    private EquipmentSizeCode equipmentSizeCode;

    @DynamoDBTypeConvertedEnum private EquipmentSupplierType supplierType;

    @DynamoDBTypeConvertedEnum private ServiceType serviceType;

    private Boolean fullIndicator;

    private Weight netWeight;

    private Volume netVolume;

    private List<EquipmentReference> references = new ArrayList<EquipmentReference>();

    private String commments;

    private SpecialServices specialServices;

    private OutOfGaugeDetails equipmentOutOfGaugeDetails;

    private BCEquipmentHaulage haulage;

    public void addReference(EquipmentReference reference) {
        if (this.references == null) {
            this.references = new ArrayList<EquipmentReference>();
        }
        references.add(reference);
    }

    public void addEquipmentIdentifier(BCEquipmentIdentifier bcEquipmentIdentifier) {
        if (equipmentIdentifiers == null) {
            this.equipmentIdentifiers = new ArrayList<BCEquipmentIdentifier>();
        }
        this.equipmentIdentifiers.add(bcEquipmentIdentifier);
    }
}

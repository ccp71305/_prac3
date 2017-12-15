package com.inttra.mercury.booking.model.INTTRABookingConfirmation.Artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;
import com.inttra.mercury.booking.model.Common.Types.VolumeType;
import com.inttra.mercury.booking.model.Common.Types.WeightType;
import com.inttra.mercury.booking.model.INTTRABookingConfirmation.Artifacts.BCEquipmentHaulage;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.EquipmentReference;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.OutOfGaugeDetails;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.ReeferDetails;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.SpecialServices;
import com.inttra.mercury.booking.model.INTTRACommon.Types.EquipmentSizeCodeType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.EquipmentSupplierType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.ServiceType;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@DynamoDBDocument
public class BCEquipment {

  private int count;

  private List<BCEquipmentIdentifier> equipmentIdentifiers = new ArrayList<BCEquipmentIdentifier>();

  private EquipmentSizeCodeType sizeCodeType;

  private String sizeCodeValue;

  private String sizeCodeDescription;

  @DynamoDBTypeConvertedEnum private EquipmentSupplierType supplierType;

  @DynamoDBTypeConvertedEnum private ServiceType serviceType;

  private Boolean fullIndicator;

  private WeightType netWeightType;

  private String netWeightValue;

  private VolumeType netVolumeType;

  private String netVolumeValue;

  private List<EquipmentReference> references = new ArrayList<EquipmentReference>();

  private String commments;

  private ReeferDetails reeferDetails;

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

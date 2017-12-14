package com.inttra.mercury.booking.model.INTTRACommon.Artifacts;

import java.util.ArrayList;
import java.util.List;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;

import com.inttra.mercury.booking.model.Common.Types.VolumeType;
import com.inttra.mercury.booking.model.Common.Types.WeightType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.EquipmentHaulage;
import com.inttra.mercury.booking.model.INTTRACommon.Types.EquipmentSizeCodeType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.EquipmentSupplierType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.ServiceType;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@DynamoDBDocument
public class Equipment {

	private int count;
	
	private Boolean identifierIsActual;

	private String identifierValue;

	private EquipmentSizeCodeType sizeCodeType;

	private String sizeCodeValue;

	private String sizeCodeDescription;

	@DynamoDBTypeConvertedEnum
	private EquipmentSupplierType supplierType;
	
	@DynamoDBTypeConvertedEnum
	private ServiceType serviceType;
	
	private Boolean fullIndicator;
	
	private WeightType netWeightType;

	private String netWeightValue;

	private VolumeType netVolumeType;

	private String netVolumeValue;
	
	private List<EquipmentReference> references = new ArrayList<EquipmentReference>();
	
	private String commments;
	
	private ReeferDetails reeferDetails;
	
	private SpecialServices specialServices;
	
	private OutOfGaugeDetails outOfGaugeDetails;
	
	private EquipmentHaulage haulage;
	
	public void addReference(EquipmentReference reference) {
		references.add(reference);
	}
}

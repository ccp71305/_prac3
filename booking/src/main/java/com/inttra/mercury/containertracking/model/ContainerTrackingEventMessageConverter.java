package com.inttra.mercury.containertracking.model;

import java.util.Arrays;
import java.util.stream.Collectors;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverter;
import com.inttra.mercury.booking.model.Common.Artifacts.Date;
import com.inttra.mercury.booking.model.Common.Types.DateFormat;

public class ContainerTrackingEventMessageConverter implements DynamoDBTypeConverter<String, ContainerTrackingEventMessage>{

	@Override
	public String convert(ContainerTrackingEventMessage containerTrackingEventMessage) {
		String[] fields = {
				containerTrackingEventMessage.getEquipmentId(),
				containerTrackingEventMessage.getCarrierScac(),
				containerTrackingEventMessage.getCarrierReferenceNumber(),
				String.valueOf(containerTrackingEventMessage.getTxSetHdrNumber()),
				containerTrackingEventMessage.getStatusCode(),
				containerTrackingEventMessage.getStatusDate() != null ? containerTrackingEventMessage.getStatusDate().getDateValue() : null,
				containerTrackingEventMessage.getStatusDate() != null ? String.valueOf(containerTrackingEventMessage.getStatusDate().getDateFormat()) : null,
				containerTrackingEventMessage.getStatusLocationCode(),
				containerTrackingEventMessage.getEquipmentTypeId(),
				containerTrackingEventMessage.getSealNumber(),
				containerTrackingEventMessage.getVesselName(),
				containerTrackingEventMessage.getConveyanceNumber(),
				containerTrackingEventMessage.getFullEmptyIndicatorCode(),
				containerTrackingEventMessage.getZip()
		};
		return Arrays.stream(fields).map(x -> x == null ? "" : x).collect(Collectors.joining("^"));
	}

	@Override
	public ContainerTrackingEventMessage unconvert(String string) {
		String[] fields = string.split("\\^");
		return ContainerTrackingEventMessage.builder()
				.equipmentId(fields[0])
				.carrierScac(fields[1])
				.carrierReferenceNumber(fields[2])
				.txSetHdrNumber(fields[3] != null ? Long.parseLong(fields[3]) : null)
				.statusCode(fields[4])
				.statusDate(new Date(fields[5], DateFormat.valueOf(fields[6])))
				.statusLocationCode(fields[7])
				.equipmentTypeId(fields[8])
				.sealNumber(fields[9])
				.vesselName(fields[10])
				.conveyanceNumber(fields[11])
				.fullEmptyIndicatorCode(fields[12])
				.zip(fields[13])
				.build();
	}
}

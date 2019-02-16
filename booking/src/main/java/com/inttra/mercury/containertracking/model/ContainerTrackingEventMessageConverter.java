package com.inttra.mercury.containertracking.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverter;
import com.inttra.mercury.booking.model.Common.Artifacts.Date;
import com.inttra.mercury.booking.model.Common.Types.DateFormat;

import java.util.Arrays;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ContainerTrackingEventMessageConverter implements DynamoDBTypeConverter<String, ContainerTrackingEventMessage>{

	private static final Logger logger = LoggerFactory.getLogger(ContainerTrackingEventMessageConverter.class);
	
	@Override
	public String convert(ContainerTrackingEventMessage containerTrackingEventMessage) {
		String[] fields = {
				"",
				"",
				containerTrackingEventMessage.getEquipmentId(),
				containerTrackingEventMessage.getCarrierScac(),
				containerTrackingEventMessage.getCarrierReferenceNumber(),
				String.valueOf(containerTrackingEventMessage.getTxSetHdrNumber()),
				containerTrackingEventMessage.getStatusCode(),
				containerTrackingEventMessage.getStatusDate() != null ? containerTrackingEventMessage.getStatusDate().getDateValue() : null,
				containerTrackingEventMessage.getStatusDate() != null && containerTrackingEventMessage.getStatusDate().getDateFormat() == DateFormat.CCYYMMDDHHMMSS ? "204" : null,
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
		if (fields.length == 16) {
			return ContainerTrackingEventMessage.builder()
					.equipmentId(fields[2])
					.carrierScac(fields[3])
					.carrierReferenceNumber(fields[4])
					.txSetHdrNumber(fields[3] != null ? Long.parseLong(fields[5]) : null)
					.statusCode(fields[6])
					.statusDate(calcStatusDate(fields[7], fields[8]))
					.statusLocationCode(fields[9])
					.equipmentTypeId(fields[10])
					.sealNumber(fields[11])
					.vesselName(fields[12])
					.conveyanceNumber(fields[13])
					.fullEmptyIndicatorCode(fields[14])
					.zip(fields[15])
					.build();
		}
		else {
			logger.warn(String.format("Could not unconvert payload: %s", string));
			return null;
		}
	}
	
    public static final Date calcStatusDate(String date, String dateFormat) {
    	switch (dateFormat) {
    	case "203":
    		return new Date(date, DateFormat.CCYYMMDDHHMM);
    	case "204":
    		return new Date(date, DateFormat.CCYYMMDDHHMMSS);
    	case "201":
    		return new Date(date, DateFormat.YYMMDDHHMM);
    	case "102":
    		return new Date(date, DateFormat.CCYYMMDD);
    	default:
    		return null;
    	}
    }
    

}

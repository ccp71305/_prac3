package com.inttra.mercury.watermill.booking.transformer;

import com.e2open.watermill.proto.logistics.BookingConfirmationTransaction;
import com.google.inject.Inject;
import com.inttra.mercury.booking.model.Common.Artifacts.Leg;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationDate;
import com.inttra.mercury.watermill.booking.type.LegDateTypeMap;
import com.inttra.mercury.watermill.booking.type.TransportLegLocationTypeMap;
import com.inttra.mercury.watermill.booking.type.TransportMeansTypeMap;
import com.inttra.mercury.watermill.booking.type.TransportModeTypeMap;
import com.inttra.mercury.watermill.booking.type.TransportStageTypeMap;

import java.util.List;

public class TransportLegTransformer {
    private final LocationTransformer locationTransformer;

    @Inject
    public TransportLegTransformer(LocationTransformer locationTransformer) {
        this.locationTransformer = locationTransformer;
    }

    public void transform(List<Leg> legs, BookingConfirmationTransaction.Builder confirmBuilder) {
        for (Leg leg : legs) {
            com.e2open.watermill.proto.logistics.Leg.Builder builder = com.e2open.watermill.proto.logistics.Leg.newBuilder();
            if (leg.getCarrierScac() != null) {
                builder.setCarrierScac(leg.getCarrierScac());
            }
            if (leg.getLloydsCode() != null) {
                builder.setLloydsCode(leg.getLloydsCode());
            }
            if (leg.getSequenceNumber() != null) {
                builder.setSequenceNumber(leg.getSequenceNumber());
            }
            if (leg.getServiceName() != null) {
                builder.setServiceName(leg.getServiceName());
            }
            if (leg.getMeans() != null) {
                builder.setMeans(TransportMeansTypeMap.resolve(leg.getMeans()));
            }
            if (leg.getMode() != null) {
                builder.setMode(TransportModeTypeMap.resolve(leg.getMode()));
            }
            if (leg.getStage() != null) {
                builder.setTransportStage(TransportStageTypeMap.resolve(leg.getStage()));
            }
            if (leg.getConveyanceNumber() != null) {
                builder.setConveyanceNumber(leg.getConveyanceNumber());
            }
            if (leg.getVesselName() != null) {
                builder.setVesselName(leg.getVesselName());
            }
            if (leg.getVesselFlagCountry() != null) {
                builder.setVesselFlagCountry(com.e2open.watermill.proto.logistics.Country.newBuilder()
                        .setCodeValue(leg.getVesselFlagCountry().getCountryCodeValue())
                        .build());
            }

            if (leg.getStartLocation() != null) {
                com.e2open.watermill.proto.logistics.Leg.LegLocation location = buildLegLocation(leg.getStartLocation());
                builder.setStartLocation(location);
            }
            if (leg.getEndLocation() != null) {
                com.e2open.watermill.proto.logistics.Leg.LegLocation location = buildLegLocation(leg.getEndLocation());
                builder.setEndLocation(location);
            }
            confirmBuilder.addTransportLegs(builder.build());
        }
    }

    private com.e2open.watermill.proto.logistics.Leg.LegLocation buildLegLocation(Location location) {
        com.e2open.watermill.proto.logistics.LocationDetails locationDetails = locationTransformer.transform(location);
        com.e2open.watermill.proto.logistics.Leg.LegLocation.Builder legLocationBuilder =
                com.e2open.watermill.proto.logistics.Leg.LegLocation.newBuilder();
        legLocationBuilder.setLocation(locationDetails)
                .setLocationType(TransportLegLocationTypeMap.resolve(location.getLocationType()));
        if (location.getLocationDates() != null) {
            for (LocationDate locationDate : location.getLocationDates()) {
                com.e2open.watermill.proto.logistics.Leg.LegDate.Builder legDateBuilder =
                        com.e2open.watermill.proto.logistics.Leg.LegDate.newBuilder();
                if (locationDate.getLocalDateTime() != null) {
                    legDateBuilder.setDate(TransformerHelper.buildDateTime(locationDate.getLocalDateTime()));
                }
                if (locationDate.getType() != null) {
                    legDateBuilder.setDateType(LegDateTypeMap.resolve(locationDate.getType()));
                }
                legLocationBuilder.addLocationDate(legDateBuilder.build());
            }
        }
        return legLocationBuilder.build();
    }
}

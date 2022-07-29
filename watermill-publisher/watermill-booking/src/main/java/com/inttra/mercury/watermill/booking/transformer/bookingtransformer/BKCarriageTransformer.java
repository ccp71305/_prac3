package com.inttra.mercury.watermill.booking.transformer.bookingtransformer;

import com.e2open.watermill.proto.logistics.BookingTransaction;
import com.google.inject.Inject;
import com.inttra.mercury.booking.model.Common.Artifacts.Leg;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationDate;
import com.inttra.mercury.watermill.booking.transformer.TransformerHelper;
import com.inttra.mercury.watermill.booking.type.CarriageDateTypeMap;
import com.inttra.mercury.watermill.booking.type.CarriageLocationTypeMap;
import com.inttra.mercury.watermill.booking.type.TransportMeansTypeMap;
import com.inttra.mercury.watermill.booking.type.TransportModeTypeMap;
import com.inttra.mercury.watermill.booking.type.TransportStageTypeMap;

import java.util.List;

public class BKCarriageTransformer {
    private final BKLocationTransformer locationTransformer;

    @Inject
    public BKCarriageTransformer(BKLocationTransformer locationTransformer) {
        this.locationTransformer = locationTransformer;
    }

    public void transform(List<Leg> legs, BookingTransaction.Builder bookingBuilder) {
        for (Leg leg : legs) {
            if (leg != null) {
                com.e2open.watermill.proto.logistics.Carriage.Builder builder = com.e2open.watermill.proto.logistics.Carriage.newBuilder();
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
                if (leg.getVesselFlagCountry() != null && leg.getVesselFlagCountry().getCountryCodeValue() != null) {
                    builder.setVesselFlagCountry(com.e2open.watermill.proto.logistics.Country.newBuilder()
                            .setCodeValue(leg.getVesselFlagCountry().getCountryCodeValue())
                            .build());
                }
                if (leg.getStartLocation() != null) {
                    com.e2open.watermill.proto.logistics.Carriage.CarriageLocation location = buildLegLocation(leg.getStartLocation());
                    builder.setStartLocation(location);
                }
                if (leg.getEndLocation() != null) {
                    com.e2open.watermill.proto.logistics.Carriage.CarriageLocation location = buildLegLocation(leg.getEndLocation());
                    builder.setEndLocation(location);
                }
                bookingBuilder.addCarriage(builder.build());
            }
        }
    }

    private com.e2open.watermill.proto.logistics.Carriage.CarriageLocation buildLegLocation(Location location) {
        com.e2open.watermill.proto.logistics.LocationDetails locationDetails = locationTransformer.transform(location);
        com.e2open.watermill.proto.logistics.Carriage.CarriageLocation.Builder legLocationBuilder =
                com.e2open.watermill.proto.logistics.Carriage.CarriageLocation.newBuilder();
        legLocationBuilder.setLocation(locationDetails)
                .setLocationType(CarriageLocationTypeMap.resolve(location.getLocationType()));
        if (location.getLocationDates() != null) {

            for (LocationDate locationDate : location.getLocationDates()) {
                if (locationDate != null) {
                    com.e2open.watermill.proto.logistics.Carriage.CarriageDate.Builder legDateBuilder =
                            com.e2open.watermill.proto.logistics.Carriage.CarriageDate.newBuilder();
                    if (locationDate.getLocalDateTime() != null) {
                        legDateBuilder.setDate(TransformerHelper.buildDateTime(locationDate.getLocalDateTime()));
                    }
                    if (locationDate.getType() != null) {
                        legDateBuilder.setDateType(CarriageDateTypeMap.resolve(locationDate.getType()));
                    }
                    legLocationBuilder.addLocationDate(legDateBuilder.build());
                }
            }
        }
        return legLocationBuilder.build();
    }
}

package com.inttra.mercury.bkfeed.transform.mapping;

import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationDateType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationIdentifierType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.TransportMeansType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.TransportModeType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.TransportStageType;
import com.inttra.mercury.common.schema.visibility.core.v1.DateTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.TransportMeansTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.TransportModeTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.TransportStageTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PILocationIdentifierTypeValues;

import java.util.HashMap;

public class EnumMapper {

    private final String TRANSPORT_STAGE_TYPE = "TransportStageType";
    private final String TRANSPORT_MODE_TYPE = "TransportModeType";
    private final String TRANSPORT_MEANS_TYPE = "TransportMeansType";
    private final String PI_LOCATION_IDENTIFIER_TYPE = "PILocationIdentifierType";
    private final String LOCATION_DATE_TYPE = "LocationDateType";

    private HashMap<String, HashMap<Enum<?>, Enum<?>>> enumHashMap;

    private static EnumMapper instance;

    private EnumMapper() {
        loadEnumMap();
    }

    public static EnumMapper getInstance(){
        if(instance == null) {
            instance =  new EnumMapper();
        }
        return instance;
    }

    private void loadEnumMap() {
        if(enumHashMap == null) {
            enumHashMap = new HashMap<>();
        }

        // TransportStageType
        setTransportStageTypeEnum();

        // TransportModeType
        setTransportModeTypeEnum();

        // Transport Means
        setTransportMeansType();

        // LocationIdentifierType
        setLocationIdentifierType();

        // Location DateType
        setLocationDateType();
    }

    private void setLocationDateType() {
        HashMap<Enum<?>, Enum<?>> locDateTypeMap = new HashMap<>();
        locDateTypeMap.put(DateTypeValues.ESTIMATED_ARRIVAL_DATE, LocationDateType.EstimatedArrivalDate);
        locDateTypeMap.put(DateTypeValues.ESTIMATED_DEPARTURE_DATE, LocationDateType.EstimatedDepartureDate);
        locDateTypeMap.put(DateTypeValues.LATEST_DELIVERY_DATE, LocationDateType.LatestDeliveryDate);
        locDateTypeMap.put(DateTypeValues.BL_RELEASE_DATE, LocationDateType.BLReleaseDate);

        enumHashMap.put(LOCATION_DATE_TYPE, locDateTypeMap);
    }

    // Set Methods
    private void setTransportStageTypeEnum() {

        HashMap<Enum<?>, Enum<?>> transportStageMap = new HashMap<>();
        transportStageMap.put(TransportStageTypeValues.MAIN_CARRIAGE, TransportStageType.MainCarriage);
        transportStageMap.put(TransportStageTypeValues.ON_CARRIAGE, TransportStageType.OnCarriage);
        transportStageMap.put(TransportStageTypeValues.PRE_CARRIAGE, TransportStageType.PreCarriage);

        enumHashMap.put(TRANSPORT_STAGE_TYPE, transportStageMap);

    }

    private void setTransportModeTypeEnum() {
        HashMap<Enum<?>, Enum<?>> transportModeMap = new HashMap<>();
        transportModeMap.put(TransportModeTypeValues.MARITIME_TRANSPORT, TransportModeType.MaritimeTransport);
        transportModeMap.put(TransportModeTypeValues.RAIL_TRANSPORT, TransportModeType.RailTransport);
        transportModeMap.put(TransportModeTypeValues.ROAD_TRANSPORT, TransportModeType.RoadTransport);
        transportModeMap.put(TransportModeTypeValues.INLAND_WATER_TRANSPORT, TransportModeType.InlandWaterTransport);
        transportModeMap.put(TransportModeTypeValues.RAIL_WATER_TRANSPORT, TransportModeType.Rail_WaterTransport);
        transportModeMap.put(TransportModeTypeValues.RAIL_ROAD_TRANSPORT, TransportModeType.Rail_RoadTransport);
        transportModeMap.put(TransportModeTypeValues.ROAD_WATER_TRANSPORT, TransportModeType.Road_WaterTransport);

        enumHashMap.put(TRANSPORT_MODE_TYPE, transportModeMap);
    }


    private void setTransportMeansType() {
        HashMap<Enum<?>, Enum<?>> transportMeansMap = new HashMap<>();
        transportMeansMap.put(TransportMeansTypeValues.CONTAINER_SHIP, TransportMeansType.ContainerShip);
        transportMeansMap.put(TransportMeansTypeValues.BULK_CARRIER, TransportMeansType.BulkCarrier);
        transportMeansMap.put(TransportMeansTypeValues.OCEAN_VESSEL, TransportMeansType.OceanVessel);
        transportMeansMap.put(TransportMeansTypeValues.FEEDER_VESSEL, TransportMeansType.FeederVessel);
        transportMeansMap.put(TransportMeansTypeValues.SHIP, TransportMeansType.Ship);
        transportMeansMap.put(TransportMeansTypeValues.RAIL, TransportMeansType.Rail);
        transportMeansMap.put(TransportMeansTypeValues.ROAD, TransportMeansType.Road);
        transportMeansMap.put(TransportMeansTypeValues.RAIL_OR_ROAD, TransportMeansType.RailOrRoad);
        transportMeansMap.put(TransportMeansTypeValues.BARGE, TransportMeansType.Barge);
        transportMeansMap.put(TransportMeansTypeValues.OTHER, TransportMeansType.Other);
        transportMeansMap.put(TransportMeansTypeValues.NOT_SPECIFIED, TransportMeansType.NotSpecified);

        enumHashMap.put(TRANSPORT_MEANS_TYPE, transportMeansMap);

    }

    private void setLocationIdentifierType() {
        HashMap<Enum<?>, Enum<?>> locIdentifierTypeMap = new HashMap<>();
        locIdentifierTypeMap.put(PILocationIdentifierTypeValues.UNLOC, LocationIdentifierType.UNLOC);

        enumHashMap.put(PI_LOCATION_IDENTIFIER_TYPE, locIdentifierTypeMap);
    }

    public TransportStageType getTransportStageType(TransportStageTypeValues transportStageTypeValue) {
        return getObject(TRANSPORT_STAGE_TYPE, transportStageTypeValue);
    }

    public TransportModeType getTransportModeType(TransportModeTypeValues transportModeTypeValues) {
        return getObject(TRANSPORT_MODE_TYPE, transportModeTypeValues);
    }

    public TransportMeansType getTransportMeanType(TransportMeansTypeValues transportMeansType) {
        return getObject(TRANSPORT_MEANS_TYPE, transportMeansType);
    }

    public LocationIdentifierType getLocationIdentifierType(PILocationIdentifierTypeValues valueType) {
        return getObject(PI_LOCATION_IDENTIFIER_TYPE, valueType);
    }

    public LocationDateType getLocationDateType(DateTypeValues dateTypeValue) {
        return getObject(LOCATION_DATE_TYPE, dateTypeValue);
    }

    private <T> T getObject(String rootKey, Enum<?> key) {
        HashMap<Enum<?>, Enum<?>> childEnumMap = enumHashMap.getOrDefault(rootKey, null);
        if(childEnumMap != null) {
            return (T) childEnumMap.getOrDefault(key, null);
        }
        return null;
    }
}

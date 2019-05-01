package com.inttra.mercury.bkfeed.transform.mapping;

import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Channel;
import com.inttra.mercury.booking.model.Common.Types.ContactType;
import com.inttra.mercury.booking.model.Common.Types.DimensionType;
import com.inttra.mercury.booking.model.Common.Types.HaulageDateType;
import com.inttra.mercury.booking.model.Common.Types.RadioactivityType;
import com.inttra.mercury.booking.model.Common.Types.TemperatureType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.AcidConcentrationType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.AirFlowType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.AtmosphereSettingType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.BookingResponseType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.ChargeType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.DangerType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.EquipmentReferenceType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.GasType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.GoodsClassificationType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.GoodsReferenceType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.HaulageArrangementType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.HazMatSubstanceType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationDateType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationIdentifierType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.ManifestFilerType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.MarinePollutantType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.MoveType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.ServiceType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.StowageType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.TransportMeansType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.TransportModeType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.TransportStageType;
import com.inttra.mercury.common.schema.shared.v3.ChannelTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.AggregationStateValues;
import com.inttra.mercury.common.schema.visibility.core.v1.AirFlowUOMTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.ControlledAtmosphereGasValues;
import com.inttra.mercury.common.schema.visibility.core.v1.DateTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.HaulageTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.ManifestFilerTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.MarinePollutantStatusValues;
import com.inttra.mercury.common.schema.visibility.core.v1.MoveTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.PackingGroupCodeTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.StowageValues;
import com.inttra.mercury.common.schema.visibility.core.v1.TemperatureUOMTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.TransportMeansTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.TransportModeTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.TransportStageTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIAcidConcentrationUOMTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCEquipReferenceTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCHaulageDateTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCMessageStateTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCResponseTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBKClassificationTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBKGoodsReferenceTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBREquipReferenceTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHaulageDateTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRMessageStateTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIChargeTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIContactTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIControlledAtmosUOMTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIDimensionUOMTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PILocationIdentifierTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIRadioactivityUOMTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PISOServiceTypeValues;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.stream.Collectors;

public class EnumMapper {

    private final String TRANSPORT_STAGE_TYPE = "TransportStageType";
    private final String TRANSPORT_MODE_TYPE = "TransportModeType";
    private final String TRANSPORT_MEANS_TYPE = "TransportMeansType";
    private final String PI_LOCATION_IDENTIFIER_TYPE = "PILocationIdentifierType";
    private final String LOCATION_DATE_TYPE = "LocationDateType";
    private final String PI_GOODS_CLASSIFICATION_TYPE = "PIGoodsClassificationType";
    private final String GOODS_REFERENCE_TYPE = "GoodsReferenceType";
    private final String DIMENSION_TYPE = "DimensionType";
    private final String TEMPERATURE_TYPE = "TemperatureType";
    private final String DANGER_TYPE = "DangerType";
    private final String HAZMAT_SUBSTANCE_TYPE = "HazmatSubstanceType";
    private final String MARINE_POLLUTANT_TYPE = "MarinePollutantType";
    private final String RADIO_ACTIVITY_TYPE = "RadioActivityType";
    private final String ACID_CONCENTRATION_TYPE = "AcidConcentrationType";
    private final String AIRFLOW_TYPE = "AirFlowType";
    private final String GAS_TYPE = "GasType";
    private final String ATMOSPHERIC_SETTING_TYPE = "AtmosphericSettingType";
    private final String EQUIPMENT_REFERENCE_TYPE = "EquipmentReferenceType";
    private final String STOWAGE_TYPE = "StowageType";
    private final String HAULAGE_ARRANGEMENT_TYPE = "HaulageArrangementType";

    private HashMap<String, HashMap<Enum<?>, Enum<?>>> enumHashMap;

    private HashMap<Enum<?>, Enum<?>> enumHashMap1;

    private static EnumMapper instance;

    private List<Class<?>> enumClassList;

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

        if(enumHashMap1 == null) {
            enumHashMap1 = new HashMap<>();
        }

        if(enumClassList == null) {
            enumClassList = new ArrayList<>();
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

        // Goods ClassificationType
        setGoodsClassificationType();

        // goodsReference Type
        setGoodsReferenceType();

        // Dimension Type
        setDimensionType();

        setTempertureType();

        setDangerType();

        setHazmatSubstanceType();

        setMarinePollutantType();

        setRadioActivityType();

        setAcidConcentrationType();

        setAirFlowType();

        setGasType();

        setAtmosphericSettingType();

        setStowageType();

        setHaulageArrangementType();

        setValues();

        enumClassList = enumHashMap1.keySet().stream().map(Enum::getClass).collect(Collectors.toList());

    }

    private void setValues() {

        // BookingState Values
        enumHashMap1.put(PIBRMessageStateTypeValues.BOOKING_REQUEST, BookingState.REQUEST);
        enumHashMap1.put(PIBRMessageStateTypeValues.BOOKING_AMENDMENT, BookingState.AMEND);
        enumHashMap1.put(PIBRMessageStateTypeValues.BOOKING_CANCELLATION, BookingState.CANCEL);


        enumHashMap1.put(PIBCMessageStateTypeValues.BOOKING_PENDING, BookingState.PENDING);
        enumHashMap1.put(PIBCMessageStateTypeValues.BOOKING_CONFIRMATION, BookingState. CONFIRM);
        enumHashMap1.put(PIBCMessageStateTypeValues.BOOKING_DECLINATION, BookingState.DECLINE);
        enumHashMap1.put(PIBCMessageStateTypeValues.BOOKING_REPLACE, BookingState.REPLACE);

        // ContactType
        enumHashMap1.put(PIContactTypeValues.INFORMATION_CONTACT, ContactType.InformationContact);
        enumHashMap1.put(PIContactTypeValues.ALTERNATE_CONTACT, ContactType.AlternateContact);
        enumHashMap1.put(PIContactTypeValues.NOTIFICATION_CONTACT, ContactType.NotificationContact);

        // MOveType
        enumHashMap1.put(MoveTypeValues.DOOR_TO_DOOR, MoveType.DoorToDoor);
        enumHashMap1.put(MoveTypeValues.DOOR_TO_PORT, MoveType.DoorToPort);
        enumHashMap1.put(MoveTypeValues.PORT_TO_DOOR, MoveType.PortToDoor);
        enumHashMap1.put(MoveTypeValues.PORT_TO_PORT, MoveType.PortToPort);

        //ServiceType
        enumHashMap1.put(PISOServiceTypeValues.FCLFCL, ServiceType.FCLFCL);
        enumHashMap1.put(PISOServiceTypeValues.LCLLCL, ServiceType.FCLLCL);

        // ManifesterType
        enumHashMap1.put(ManifestFilerTypeValues.CARRIER, ManifestFilerType.Carrier);
        enumHashMap1.put(ManifestFilerTypeValues.NOT_CARRIER, ManifestFilerType.NotCarrier);

        // ResponseType
        enumHashMap1.put(PIBCResponseTypeValues.ACCEPTED, BookingResponseType.Accepted);
        enumHashMap1.put(PIBCResponseTypeValues.CONDITIONALLY_ACCEPTED, BookingResponseType.ConditionallyAccepted);

        // BCChargeType
        enumHashMap1.put(PIChargeTypeValues.ADDITIONAL, ChargeType.Additional);
        enumHashMap1.put(PIChargeTypeValues.OCEAN_FREIGHT, ChargeType.OceanFreight);
        enumHashMap1.put(PIChargeTypeValues.DESTINATION_HAULAGE, ChargeType.DestinationHaulage);
        enumHashMap1.put(PIChargeTypeValues.DESTINATION_TERMINAL_HANDLING, ChargeType.DestinationTerminalHandling);
        enumHashMap1.put(PIChargeTypeValues.ORIGIN_TERMINAL_HANDLING, ChargeType.OriginTerminalHandling);
        enumHashMap1.put(PIChargeTypeValues.ORIGIN_HAULAGE, ChargeType.OriginHaulage);
        enumHashMap1.put(PIChargeTypeValues.ALL_CHARGES, ChargeType.AllCharges);


        // BRHaulageDateType
        enumHashMap1.put(PIBRHaulageDateTypeValues.REQUESTED_DOOR_DELIVERY_DATE, HaulageDateType.RequestedDoorDeliveryDate);
        enumHashMap1.put(PIBRHaulageDateTypeValues.EMPTY_POSITIONING_DATE, HaulageDateType.EmptyPositioningDate);
        enumHashMap1.put(PIBRHaulageDateTypeValues.FULL_PICK_UP_DATE_TIME, HaulageDateType.FullPickUpDateTime);
        enumHashMap1.put(PIBRHaulageDateTypeValues.REQUESTED_POSITION_DATE_AT_STOP_OFF, HaulageDateType.RequestedPositionDateAtStopOff);
        enumHashMap1.put(PIBRHaulageDateTypeValues.REQUESTED_EMPTY_PICK_UP_DATE, HaulageDateType.RequestedEmptyPickUpDate);


        enumHashMap1.put(PIBCHaulageDateTypeValues.EMPTY_POSITIONING_DATE, HaulageDateType.EmptyPositioningDate);
        enumHashMap1.put(PIBCHaulageDateTypeValues.ESTIMATED_DOOR_DELIVERY_DATE, HaulageDateType.EstimatedDoorDeliveryDate);
        enumHashMap1.put(PIBCHaulageDateTypeValues.FULL_PICK_UP_DATE_TIME, HaulageDateType.FullPickUpDateTime);
        enumHashMap1.put(PIBCHaulageDateTypeValues.EARLIEST_DROP_OFF_DATE, HaulageDateType.EarliestDropOffDate);
        enumHashMap1.put(PIBCHaulageDateTypeValues.CLOSING_DATE, HaulageDateType.ClosingDate);
        enumHashMap1.put(PIBCHaulageDateTypeValues.EMPTY_PICKUP_DATE, HaulageDateType.EmptyPickupDate);
        enumHashMap1.put(PIBCHaulageDateTypeValues.STOP_OFF_POSITIONING_DATE, HaulageDateType.StopOffPositioningDate);

        //EquipmentRefernces

        enumHashMap1.put(PIBREquipReferenceTypeValues.CANADIAN_CARGO_CONTROL_NUMBER, EquipmentReferenceType.CanadianCargoControlNumber);
        enumHashMap1.put(PIBREquipReferenceTypeValues.VEHICLE_IDENTIFICATION_NUMBER, EquipmentReferenceType.VehicleIdentificationNumber);
        enumHashMap1.put(PIBREquipReferenceTypeValues.PURCHASE_ORDER_NUMBER, EquipmentReferenceType.PurchaseOrderNumber);
        enumHashMap1.put(PIBREquipReferenceTypeValues.UNIQUE_CONSIGNMENT_NUMBER, EquipmentReferenceType.UniqueConsignmentNumber);
        enumHashMap1.put(PIBREquipReferenceTypeValues.CUSTOMER_LOAD_REFERENCE, EquipmentReferenceType.CustomerLoadReference);


        enumHashMap1.put(PIBCEquipReferenceTypeValues.VEHICLE_IDENTIFICATION_NUMBER, EquipmentReferenceType.VehicleIdentificationNumber);
        enumHashMap1.put(PIBCEquipReferenceTypeValues.PURCHASE_ORDER_NUMBER, EquipmentReferenceType.PurchaseOrderNumber);
        enumHashMap1.put(PIBCEquipReferenceTypeValues.UNIQUE_CONSIGNMENT_NUMBER, EquipmentReferenceType.UniqueConsignmentNumber);
        enumHashMap1.put(PIBCEquipReferenceTypeValues.CANADIAN_CARGO_CONTROL_NUMBER, EquipmentReferenceType.CanadianCargoControlNumber);
        enumHashMap1.put(PIBCEquipReferenceTypeValues.CUSTOMER_LOAD_REFERENCE, EquipmentReferenceType.CustomerLoadReference);
        enumHashMap1.put(PIBCEquipReferenceTypeValues.CONTAINER_RELEASE_NUMBER, EquipmentReferenceType.ContainerReleaseNumber);


        // ChannelType
        enumHashMap1.put(ChannelTypeValues.I_ACT, Channel.WEB);
        enumHashMap1.put(ChannelTypeValues.I_LINK, Channel.EDI);
        enumHashMap1.put(ChannelTypeValues.I_DESKTOP, Channel.DESKTOP);
        enumHashMap1.put(ChannelTypeValues.I_WEBSERVICE, Channel.API);
    }


    private void setHaulageArrangementType() {
        HashMap<Enum<?>, Enum<?>> typeMap = new HashMap<>();
        typeMap.put(HaulageTypeValues.CARRIER_CARRIER, HaulageArrangementType.CarrierCarrier);
        typeMap.put(HaulageTypeValues.CARRIER_MERCHANT, HaulageArrangementType.CarrierMerchant);
        typeMap.put(HaulageTypeValues.MERCHANT_CARRIER, HaulageArrangementType.MerchantCarrier);
        typeMap.put(HaulageTypeValues.MERCHANT_MERCHANT, HaulageArrangementType.MerchantMerchant);
        enumHashMap.put(HAULAGE_ARRANGEMENT_TYPE, typeMap);
    }

    public HaulageArrangementType getHaulageArrangementType(HaulageTypeValues haulageArrangement) {
        return getObject(HAULAGE_ARRANGEMENT_TYPE, haulageArrangement);
    }

    private void setStowageType() {
        HashMap<Enum<?>, Enum<?>> typeMap = new HashMap<>();
        typeMap.put(StowageValues.ABOVE_DECK, StowageType.AboveDeck);
        typeMap.put(StowageValues.BELOW_DECK, StowageType.BelowDeck);
        enumHashMap.put(STOWAGE_TYPE, typeMap);
    }

    public StowageType getStowageType(StowageValues stowageValue) {
        return getObject(STOWAGE_TYPE, stowageValue);
    }


    private void setAtmosphericSettingType() {
        HashMap<Enum<?>, Enum<?>> typeMap = new HashMap<>();
        typeMap.put(PIControlledAtmosUOMTypeValues.PERCENT, AtmosphereSettingType.Percent);
        enumHashMap.put(ATMOSPHERIC_SETTING_TYPE, typeMap);
    }

    public AtmosphereSettingType getAtmosphericSettingType(PIControlledAtmosUOMTypeValues piAtmosphericType) {
        return getObject(ATMOSPHERIC_SETTING_TYPE, piAtmosphericType);
    }

    private void setGasType() {
        HashMap<Enum<?>, Enum<?>> typeMap = new HashMap<>();
        typeMap.put(ControlledAtmosphereGasValues.CARBON_DIOXIDE, GasType.CARBON_DIOXIDE);
        typeMap.put(ControlledAtmosphereGasValues.NITROGEN, GasType.NITROGEN);
        typeMap.put(ControlledAtmosphereGasValues.OXYGEN, GasType.OXYGEN);
        enumHashMap.put(GAS_TYPE, typeMap);
    }

    public GasType getGasType(ControlledAtmosphereGasValues piGasType) {
        return getObject(GAS_TYPE, piGasType);
    }

    private void setAirFlowType() {
        HashMap<Enum<?>, Enum<?>> typeMap = new HashMap<>();
        typeMap.put(AirFlowUOMTypeValues.CBM, AirFlowType.CBM);
        typeMap.put(AirFlowUOMTypeValues.CBF, AirFlowType.CFT);
        enumHashMap.put(AIRFLOW_TYPE, typeMap);
    }

    public AirFlowType getAirFlowType(AirFlowUOMTypeValues piAirFlowType) {
        return getObject(AIRFLOW_TYPE, piAirFlowType);
    }

    private void setAcidConcentrationType() {
        HashMap<Enum<?>, Enum<?>> typeMap = new HashMap<>();
        typeMap.put(PIAcidConcentrationUOMTypeValues.PERCANTAGE_OF_ACIDVS_WATER, AcidConcentrationType.PIW);
        enumHashMap.put(ACID_CONCENTRATION_TYPE, typeMap);
    }

    public AcidConcentrationType getAcidConcentrationType(PIAcidConcentrationUOMTypeValues piAcidConcentrationType) {
        return getObject(ACID_CONCENTRATION_TYPE, piAcidConcentrationType);
    }

    private void setRadioActivityType() {
        HashMap<Enum<?>, Enum<?>> typeMap = new HashMap<>();
        typeMap.put(PIRadioactivityUOMTypeValues.MEGA_BECQUERELS, RadioactivityType.MBQ);
        enumHashMap.put(RADIO_ACTIVITY_TYPE, typeMap);
    }

    public RadioactivityType getRadioActivityType(PIRadioactivityUOMTypeValues piRadioactivityUOMType) {
        return getObject(RADIO_ACTIVITY_TYPE, piRadioactivityUOMType);
    }

    private void setMarinePollutantType() {
        HashMap<Enum<?>, Enum<?>> typeMap = new HashMap<>();
        typeMap.put(MarinePollutantStatusValues.MARINE_POLLUTANT, MarinePollutantType.MarinePollutant);
        typeMap.put(MarinePollutantStatusValues.NOT_MARINE_POLLUTANT, MarinePollutantType.NotMarinePollutant);
        typeMap.put(MarinePollutantStatusValues.SEVERE_MARINE_POLLUTANT, MarinePollutantType.SevereMarinePollutant);
        enumHashMap.put(MARINE_POLLUTANT_TYPE, typeMap);
    }

    public MarinePollutantType getMarinePollutantType(MarinePollutantStatusValues piMarinePollutantType) {
        return getObject(MARINE_POLLUTANT_TYPE, piMarinePollutantType);
    }

    private void setHazmatSubstanceType() {
        HashMap<Enum<?>, Enum<?>> typeMap = new HashMap<>();
        typeMap.put(AggregationStateValues.SOLID, HazMatSubstanceType.Solid);
        typeMap.put(AggregationStateValues.LIQUID, HazMatSubstanceType.Liquid);
        typeMap.put(AggregationStateValues.GAS, HazMatSubstanceType.Gas);
        enumHashMap.put(HAZMAT_SUBSTANCE_TYPE, typeMap);
    }

    public HazMatSubstanceType getHazMatSubstanceType(AggregationStateValues piAggreStateValue) {
        return getObject(HAZMAT_SUBSTANCE_TYPE, piAggreStateValue);
    }

    private void setDangerType() {
        HashMap<Enum<?>, Enum<?>> typeMap = new HashMap<>();
        typeMap.put(PackingGroupCodeTypeValues.GREAT_DANGER, DangerType.GreatDanger);
        typeMap.put(PackingGroupCodeTypeValues.MEDIUM_DANGER, DangerType.MediumDanger);
        typeMap.put(PackingGroupCodeTypeValues.MINOR_DANGER, DangerType.MinorDanger);
        enumHashMap.put(DANGER_TYPE, typeMap);
    }

    public DangerType getDangerType(PackingGroupCodeTypeValues piPackagingGroupCodeValue) {
        return getObject(DANGER_TYPE, piPackagingGroupCodeValue);
    }

    private void setTempertureType() {
        HashMap<Enum<?>, Enum<?>> typeMap = new HashMap<>();
        typeMap.put(TemperatureUOMTypeValues.CEL, TemperatureType.CEL);
        typeMap.put(TemperatureUOMTypeValues.CEL, TemperatureType.CEL);
        enumHashMap.put(TEMPERATURE_TYPE, typeMap);
    }

    public TemperatureType getTemperatureType(TemperatureUOMTypeValues piTemperatureType) {
        return getObject(TEMPERATURE_TYPE, piTemperatureType);
    }

    private void setDimensionType() {
        HashMap<Enum<?>, Enum<?>> dimensionTypeMap = new HashMap<>();
        dimensionTypeMap.put(PIDimensionUOMTypeValues.FEET, DimensionType.Feet);
        dimensionTypeMap.put(PIDimensionUOMTypeValues.METER, DimensionType.Meter);

        enumHashMap.put(DIMENSION_TYPE, dimensionTypeMap);
    }

    public DimensionType getDimensionType(PIDimensionUOMTypeValues piDimensionUOMType) {
        return getObject(DIMENSION_TYPE, piDimensionUOMType);
    }

    private void setGoodsReferenceType() {
        HashMap<Enum<?>, Enum<?>> goodsReferenceTypeMap = new HashMap<>();
        goodsReferenceTypeMap.put(PIBKGoodsReferenceTypeValues.STOCK_KEEPING_UNIT, GoodsReferenceType.StockKeepingUnit);
        goodsReferenceTypeMap.put(PIBKGoodsReferenceTypeValues.VEHICLE_IDENTIFICATION_NUMBER, GoodsReferenceType.VehicleIdentificationNumber);
        goodsReferenceTypeMap.put(PIBKGoodsReferenceTypeValues.PURCHASE_ORDER_NUMBER, GoodsReferenceType.PurchaseOrderNumber);
        goodsReferenceTypeMap.put(PIBKGoodsReferenceTypeValues.EXPORT_LICENSE_NUMBER, GoodsReferenceType.ExportLicenseNumber);
        goodsReferenceTypeMap.put(PIBKGoodsReferenceTypeValues.CANADIAN_CARGO_CONTROL_NUMBER, GoodsReferenceType.CanadianCargoControlNumber);
        goodsReferenceTypeMap.put(PIBKGoodsReferenceTypeValues.UNIQUE_CONSIGNMENT_NUMBER, GoodsReferenceType.UniqueConsignmentNumber);

        enumHashMap.put(GOODS_REFERENCE_TYPE, goodsReferenceTypeMap);
    }

    public GoodsReferenceType getGoodsReferenceType(PIBKGoodsReferenceTypeValues piGoodsReferenceTypeValue) {
        return getObject(GOODS_REFERENCE_TYPE, piGoodsReferenceTypeValue);
    }

    private void setGoodsClassificationType() {
        HashMap<Enum<?>, Enum<?>> goodsClassificationTypeMap = new HashMap<>();
        goodsClassificationTypeMap.put(PIBKClassificationTypeValues.WCO, GoodsClassificationType.WCO);
        goodsClassificationTypeMap.put(PIBKClassificationTypeValues.SCHED_B, GoodsClassificationType.SchedB);

        enumHashMap.put(PI_GOODS_CLASSIFICATION_TYPE, goodsClassificationTypeMap);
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

    public GoodsClassificationType getGoodsClassificationType(PIBKClassificationTypeValues pibkClassificationType) {
        return getObject(PI_GOODS_CLASSIFICATION_TYPE, pibkClassificationType);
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

    public  <T> T getEnumObject(Enum<?> key) {
        if(key != null && !enumClassList.contains(key.getClass())) {
            throw new RuntimeException("EnumMapping missing for the class : " + key.getClass().getName());
        }
        return (T) enumHashMap1.getOrDefault(key, null);
    }
}

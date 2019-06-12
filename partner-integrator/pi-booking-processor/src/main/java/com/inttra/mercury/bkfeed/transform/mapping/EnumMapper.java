package com.inttra.mercury.bkfeed.transform.mapping;

import com.inttra.mercury.booking.inbound.confirmation.types.BCPendingReasonType;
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
import com.inttra.mercury.booking.model.INTTRACommon.Types.BillOfLadingStatusType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.BillOfLadingType;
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
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.ManifestFilerType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.MarinePollutantType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.MoveType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.model.INTTRACommon.Types.ReferenceType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.ServiceType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.StowageType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.TransportMeansType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.TransportModeType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.TransportStageType;
import com.inttra.mercury.common.schema.shared.v3.ChannelTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.AggregationStateValues;
import com.inttra.mercury.common.schema.visibility.core.v1.AirFlowUOMTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.BillOfLadingStatusTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.BillOfLadingTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.ControlledAtmosphereGasValues;
import com.inttra.mercury.common.schema.visibility.core.v1.DateTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.HaulageTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.LocationTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.ManifestFilerTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.MarinePollutantStatusValues;
import com.inttra.mercury.common.schema.visibility.core.v1.MoveTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.PackingGroupCodeTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.ReferenceTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.StowageValues;
import com.inttra.mercury.common.schema.visibility.core.v1.TemperatureUOMTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.TransportMeansTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.TransportModeTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.TransportStageTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIAcidConcentrationUOMTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCEquipReferenceTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCHaulageDateTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCHdrLocDateTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCHdrLocationTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCHdrReferenceTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCLegDateTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCMessageStateTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCPendingReasonTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCResponseTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBKClassificationTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBKGoodsReferenceTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRChargeLocationTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBREquipReferenceTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHaulageDateTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHdrLocDateTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHdrLocationTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHdrPartyTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHdrReferenceTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRLegDateTypeValues;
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
        if(enumHashMap1 == null) {
            enumHashMap1 = new HashMap<>();
        }

        if(enumClassList == null) {
            enumClassList = new ArrayList<>();
        }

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
        enumHashMap1.put(ManifestFilerTypeValues.CARRIER, ManifestFilerType.Carrier_NVO);
        enumHashMap1.put(ManifestFilerTypeValues.NOT_CARRIER, ManifestFilerType.Customer);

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

        // HaulageTypeValues
        enumHashMap1.put(HaulageTypeValues.CARRIER_CARRIER, HaulageArrangementType.CarrierCarrier);
        enumHashMap1.put(HaulageTypeValues.CARRIER_MERCHANT, HaulageArrangementType.CarrierMerchant);
        enumHashMap1.put(HaulageTypeValues.MERCHANT_CARRIER, HaulageArrangementType.MerchantCarrier);
        enumHashMap1.put(HaulageTypeValues.MERCHANT_MERCHANT, HaulageArrangementType.MerchantMerchant);

        enumHashMap1.put(StowageValues.ABOVE_DECK, StowageType.AboveDeck);
        enumHashMap1.put(StowageValues.BELOW_DECK, StowageType.BelowDeck);

        enumHashMap1.put(PIControlledAtmosUOMTypeValues.PERCENT, AtmosphereSettingType.Percent);

        enumHashMap1.put(ControlledAtmosphereGasValues.CARBON_DIOXIDE, GasType.CARBON_DIOXIDE);
        enumHashMap1.put(ControlledAtmosphereGasValues.NITROGEN, GasType.NITROGEN);
        enumHashMap1.put(ControlledAtmosphereGasValues.OXYGEN, GasType.OXYGEN);

        enumHashMap1.put(AirFlowUOMTypeValues.CBM, AirFlowType.CBM);
        enumHashMap1.put(AirFlowUOMTypeValues.CBF, AirFlowType.CFT);

        enumHashMap1.put(PIAcidConcentrationUOMTypeValues.PERCANTAGE_OF_ACIDVS_WATER, AcidConcentrationType.PIW);

        enumHashMap1.put(PIRadioactivityUOMTypeValues.MEGA_BECQUERELS, RadioactivityType.MBQ);

        enumHashMap1.put(MarinePollutantStatusValues.MARINE_POLLUTANT, MarinePollutantType.MarinePollutant);
        enumHashMap1.put(MarinePollutantStatusValues.NOT_MARINE_POLLUTANT, MarinePollutantType.NotMarinePollutant);
        enumHashMap1.put(MarinePollutantStatusValues.SEVERE_MARINE_POLLUTANT, MarinePollutantType.SevereMarinePollutant);

        enumHashMap1.put(AggregationStateValues.SOLID, HazMatSubstanceType.Solid);
        enumHashMap1.put(AggregationStateValues.LIQUID, HazMatSubstanceType.Liquid);
        enumHashMap1.put(AggregationStateValues.GAS, HazMatSubstanceType.Gas);

        enumHashMap1.put(PackingGroupCodeTypeValues.GREAT_DANGER, DangerType.GreatDanger);
        enumHashMap1.put(PackingGroupCodeTypeValues.MEDIUM_DANGER, DangerType.MediumDanger);
        enumHashMap1.put(PackingGroupCodeTypeValues.MINOR_DANGER, DangerType.MinorDanger);

        enumHashMap1.put(TemperatureUOMTypeValues.CEL, TemperatureType.CEL);
        enumHashMap1.put(TemperatureUOMTypeValues.FAH, TemperatureType.FAH);

        enumHashMap1.put(PIDimensionUOMTypeValues.FEET, DimensionType.Feet);
        enumHashMap1.put(PIDimensionUOMTypeValues.METER, DimensionType.Meter);

        enumHashMap1.put(PIBKGoodsReferenceTypeValues.STOCK_KEEPING_UNIT, GoodsReferenceType.StockKeepingUnit);
        enumHashMap1.put(PIBKGoodsReferenceTypeValues.VEHICLE_IDENTIFICATION_NUMBER, GoodsReferenceType.VehicleIdentificationNumber);
        enumHashMap1.put(PIBKGoodsReferenceTypeValues.PURCHASE_ORDER_NUMBER, GoodsReferenceType.PurchaseOrderNumber);
        enumHashMap1.put(PIBKGoodsReferenceTypeValues.EXPORT_LICENSE_NUMBER, GoodsReferenceType.ExportLicenseNumber);
        enumHashMap1.put(PIBKGoodsReferenceTypeValues.CANADIAN_CARGO_CONTROL_NUMBER, GoodsReferenceType.CanadianCargoControlNumber);
        enumHashMap1.put(PIBKGoodsReferenceTypeValues.UNIQUE_CONSIGNMENT_NUMBER, GoodsReferenceType.UniqueConsignmentNumber);

        enumHashMap1.put(PIBKClassificationTypeValues.WCO, GoodsClassificationType.WCO);
        enumHashMap1.put(PIBKClassificationTypeValues.SCHED_B, GoodsClassificationType.SchedB);

        enumHashMap1.put(DateTypeValues.ESTIMATED_ARRIVAL_DATE, LocationDateType.EstimatedArrivalDate);
        enumHashMap1.put(DateTypeValues.ESTIMATED_DEPARTURE_DATE, LocationDateType.EstimatedDepartureDate);
        enumHashMap1.put(DateTypeValues.LATEST_DELIVERY_DATE, LocationDateType.LatestDeliveryDate);
        enumHashMap1.put(DateTypeValues.BL_RELEASE_DATE, LocationDateType.BLReleaseDate);


        enumHashMap1.put(TransportStageTypeValues.MAIN_CARRIAGE, TransportStageType.MainCarriage);
        enumHashMap1.put(TransportStageTypeValues.ON_CARRIAGE, TransportStageType.OnCarriage);
        enumHashMap1.put(TransportStageTypeValues.PRE_CARRIAGE, TransportStageType.PreCarriage);

        enumHashMap1.put(TransportModeTypeValues.MARITIME_TRANSPORT, TransportModeType.MaritimeTransport);
        enumHashMap1.put(TransportModeTypeValues.RAIL_TRANSPORT, TransportModeType.RailTransport);
        enumHashMap1.put(TransportModeTypeValues.ROAD_TRANSPORT, TransportModeType.RoadTransport);
        enumHashMap1.put(TransportModeTypeValues.INLAND_WATER_TRANSPORT, TransportModeType.InlandWaterTransport);
        enumHashMap1.put(TransportModeTypeValues.RAIL_WATER_TRANSPORT, TransportModeType.Rail_WaterTransport);
        enumHashMap1.put(TransportModeTypeValues.RAIL_ROAD_TRANSPORT, TransportModeType.Rail_RoadTransport);
        enumHashMap1.put(TransportModeTypeValues.ROAD_WATER_TRANSPORT, TransportModeType.Road_WaterTransport);

        enumHashMap1.put(TransportMeansTypeValues.CONTAINER_SHIP, TransportMeansType.ContainerShip);
        enumHashMap1.put(TransportMeansTypeValues.BULK_CARRIER, TransportMeansType.BulkCarrier);
        enumHashMap1.put(TransportMeansTypeValues.OCEAN_VESSEL, TransportMeansType.OceanVessel);
        enumHashMap1.put(TransportMeansTypeValues.FEEDER_VESSEL, TransportMeansType.FeederVessel);
        enumHashMap1.put(TransportMeansTypeValues.SHIP, TransportMeansType.Ship);
        enumHashMap1.put(TransportMeansTypeValues.RAIL, TransportMeansType.Rail);
        enumHashMap1.put(TransportMeansTypeValues.ROAD, TransportMeansType.Road);
        enumHashMap1.put(TransportMeansTypeValues.RAIL_OR_ROAD, TransportMeansType.RailOrRoad);
        enumHashMap1.put(TransportMeansTypeValues.BARGE, TransportMeansType.Barge);
        enumHashMap1.put(TransportMeansTypeValues.OTHER, TransportMeansType.Other);
        enumHashMap1.put(TransportMeansTypeValues.NOT_SPECIFIED, TransportMeansType.NotSpecified);

        enumHashMap1.put(PILocationIdentifierTypeValues.UNLOC, LocationIdentifierType.UNLOC);

        enumHashMap1.put(BillOfLadingStatusTypeValues.FREIGHTED, BillOfLadingStatusType.Freighted);
        enumHashMap1.put(BillOfLadingStatusTypeValues.NOT_FREIGHTED, BillOfLadingStatusType.NotFreighted);

        enumHashMap1.put(BillOfLadingTypeValues.BILL_OF_LADING_COPY, BillOfLadingType.BillOfLadingCopy);
        enumHashMap1.put(BillOfLadingTypeValues.BILL_OF_LADING_ORIGINAL, BillOfLadingType.BillOfLadingOriginal);
        enumHashMap1.put(BillOfLadingTypeValues.SEA_WAY_BILL, BillOfLadingType.SeaWayBill);
        enumHashMap1.put(BillOfLadingTypeValues.HOUSE_BILL, BillOfLadingType.HouseBill);

        enumHashMap1.put(LocationTypeValues.BL_RELEASE_OFFICE, LocationType.BLReleaseOffice);
        enumHashMap1.put(LocationTypeValues.PLACE_OF_PAYMENT, LocationType.PlaceOfPayment);
        enumHashMap1.put(LocationTypeValues.GOODS_ORIGIN, LocationType.GoodsOrigin);
        enumHashMap1.put(LocationTypeValues.BOOKING_OFFICE, LocationType.BookingOffice);
        enumHashMap1.put(LocationTypeValues.PLACE_OF_DELIVERY, LocationType.PlaceOfDelivery);
        enumHashMap1.put(LocationTypeValues.PLACE_OF_RECEIPT, LocationType.PlaceOfReceipt);
        enumHashMap1.put(LocationTypeValues.PROHIBITED_TRANSSHIPMENT_LOCATION, LocationType.ProhibitedTransshipmentLocation);
        enumHashMap1.put(LocationTypeValues.REQUESTED_TRANSSHIPMENT_LOCATION, LocationType.RequestedTransshipmentLocation);
        enumHashMap1.put(LocationTypeValues.FINAL_PORT_FOR_AMS_DOCUMENTATION, LocationType.FinalPortForAMSDocumentation);
        enumHashMap1.put(LocationTypeValues.FIRST_FOREIGN_PORT_OF_ACCEPTANCE, LocationType.FirstForeignPortOfAcceptance);
        enumHashMap1.put(LocationTypeValues.FIRST_US_PORT, LocationType.FirstUSPort);
        enumHashMap1.put(LocationTypeValues.LAST_NON_US_PORT, LocationType.LastNonUSPort);
        enumHashMap1.put(LocationTypeValues.PORT_OF_DISCHARGE, LocationType.PlaceOfDischarge);
        enumHashMap1.put(LocationTypeValues.PORT_OF_LOAD, LocationType.PlaceOfLoad);


        enumHashMap1.put(ReferenceTypeValues.FREIGHT_TARIFF_NUMBER, ReferenceType.FreightTariffNumber);
        enumHashMap1.put(ReferenceTypeValues.CONTRACT_PARTY_REFERENCE_NUMBER, ReferenceType.ContractPartyReferenceNumber);
        enumHashMap1.put(ReferenceTypeValues.OUTBOUND_BOOKING_AGENT_REF_NUMBER, ReferenceType.OutboundBookingAgentRefNumber);
        enumHashMap1.put(ReferenceTypeValues.VEHICLE_IDENTIFICATION_NUMBER, ReferenceType.VehicleIdentificationNumber);
        enumHashMap1.put(ReferenceTypeValues.CONSIGNEE_REFERENCE_NUMBER, ReferenceType.ConsigneeReferenceNumber);
        enumHashMap1.put(ReferenceTypeValues.BILL_OF_LADING_NUMBER, ReferenceType.BillOfLadingNumber);
        enumHashMap1.put(ReferenceTypeValues.BOOKING_NUMBER, ReferenceType.BookingNumber);
        enumHashMap1.put(ReferenceTypeValues.CARRIER_SOURCE_BOOKING_NUMBER, ReferenceType.CarrierSourceBookingNumber);
        enumHashMap1.put(ReferenceTypeValues.LOCAL_BOOKING_NUMBER, ReferenceType.LocalBookingNumber);
        enumHashMap1.put(ReferenceTypeValues.CONTRACT_NUMBER, ReferenceType.ContractNumber);
        enumHashMap1.put(ReferenceTypeValues.INVOICE_NUMBER, ReferenceType.InvoiceNumber);
        enumHashMap1.put(ReferenceTypeValues.FREIGHT_FORWARDER_REF_NUMBER, ReferenceType.FreightForwarderRefNumber);
        enumHashMap1.put(ReferenceTypeValues.CONTRACT_LINE_ITEM_NUMBER, ReferenceType.ContractLineItemNumber);
        enumHashMap1.put(ReferenceTypeValues.PURCHASE_ORDER_NUMBER, ReferenceType.PurchaseOrderNumber);
        enumHashMap1.put(ReferenceTypeValues.SHIPPER_REFERENCE_NUMBER, ReferenceType.ShipperReferenceNumber);
        enumHashMap1.put(ReferenceTypeValues.INTTRA_REFERENCE_NUMBER, ReferenceType.INTTRAReferenceNumber);
        enumHashMap1.put(ReferenceTypeValues.CANADIAN_CARGO_CONTROL_NUMBER, ReferenceType.CanadianCargoControlNumber);
        enumHashMap1.put(ReferenceTypeValues.INTERNAL_TRANSACTION_NUMBER, ReferenceType.InternalTransactionNumber);
        enumHashMap1.put(ReferenceTypeValues.GOVT_ASSIGNED_IDENTIFIER, ReferenceType.GovtAssignedIdentifier);
        enumHashMap1.put(ReferenceTypeValues.EXPORT_LICENSE_NUMBER, ReferenceType.ExportLicenseNumber);
        enumHashMap1.put(ReferenceTypeValues.EXPORTERS_REFERENCE_NUMBER, ReferenceType.ExportersReferenceNumber);
        enumHashMap1.put(ReferenceTypeValues.UNIQUE_CONSIGNMENT_NUMBER, ReferenceType.UniqueConsignmentNumber);
        enumHashMap1.put(ReferenceTypeValues.CONTAINER_RELEASE_NUMBER, ReferenceType.ContainerReleaseNumber);
        enumHashMap1.put(ReferenceTypeValues.SHIPMENT_ID, ReferenceType.ShipmentID);


        enumHashMap1.put(PIBCHdrLocationTypeValues.FINAL_PORT_FOR_AMS_DOCUMENTATION, LocationType.FinalPortForAMSDocumentation);
        enumHashMap1.put(PIBCHdrLocationTypeValues.FIRST_FOREIGN_PORT_OF_ACCEPTANCE, LocationType.FirstForeignPortOfAcceptance);
        enumHashMap1.put(PIBCHdrLocationTypeValues.FIRST_US_PORT, LocationType.FirstUSPort);
        enumHashMap1.put(PIBCHdrLocationTypeValues.LAST_NON_US_PORT, LocationType.LastNonUSPort);

        enumHashMap1.put(PIBRHdrLocationTypeValues.BL_RELEASE_OFFICE, LocationType.BLReleaseOffice);
        enumHashMap1.put(PIBRHdrLocationTypeValues.PLACE_OF_PAYMENT, LocationType.PlaceOfPayment);
        enumHashMap1.put(PIBRHdrLocationTypeValues.GOODS_ORIGIN, LocationType.GoodsOrigin);
        enumHashMap1.put(PIBRHdrLocationTypeValues.PLACE_OF_RECEIPT, LocationType.PlaceOfReceipt);
        enumHashMap1.put(PIBRHdrLocationTypeValues.PLACE_OF_DELIVERY, LocationType.PlaceOfDelivery);
        enumHashMap1.put(PIBRHdrLocationTypeValues.PROHIBITED_TRANSSHIPMENT_LOCATION, LocationType.ProhibitedTransshipmentLocation);
        enumHashMap1.put(PIBRHdrLocationTypeValues.REQUESTED_TRANSSHIPMENT_LOCATION, LocationType.RequestedTransshipmentLocation);
        enumHashMap1.put(PIBRHdrLocationTypeValues.BOOKING_OFFICE, LocationType.BookingOffice);


        enumHashMap1.put(PIBRChargeLocationTypeValues.PLACE_OF_PAYMENT, LocationType.PlaceOfPayment);

        enumHashMap1.put(PIBRHdrReferenceTypeValues.FREIGHT_TARIFF_NUMBER, ReferenceType.FreightTariffNumber);
        enumHashMap1.put(PIBRHdrReferenceTypeValues.CONTRACT_PARTY_REFERENCE_NUMBER, ReferenceType.ContractPartyReferenceNumber);
        enumHashMap1.put(PIBRHdrReferenceTypeValues.OUTBOUND_BOOKING_AGENT_REF_NUMBER, ReferenceType.OutboundBookingAgentRefNumber);
        enumHashMap1.put(PIBRHdrReferenceTypeValues.VEHICLE_IDENTIFICATION_NUMBER, ReferenceType.VehicleIdentificationNumber);
        enumHashMap1.put(PIBRHdrReferenceTypeValues.CONSIGNEE_REFERENCE_NUMBER, ReferenceType.ConsigneeReferenceNumber);
        enumHashMap1.put(PIBRHdrReferenceTypeValues.BILL_OF_LADING_NUMBER, ReferenceType.BillOfLadingNumber);
        enumHashMap1.put(PIBRHdrReferenceTypeValues.BOOKING_NUMBER, ReferenceType.BookingNumber);
        enumHashMap1.put(PIBRHdrReferenceTypeValues.CONTRACT_NUMBER, ReferenceType.ContractNumber);
        enumHashMap1.put(PIBRHdrReferenceTypeValues.EXPORT_LICENSE_NUMBER, ReferenceType.ExportLicenseNumber);
        enumHashMap1.put(PIBRHdrReferenceTypeValues.FREIGHT_FORWARDER_REF_NUMBER, ReferenceType.FreightForwarderRefNumber);
        enumHashMap1.put(PIBRHdrReferenceTypeValues.CONTRACT_LINE_ITEM_NUMBER, ReferenceType.ContractLineItemNumber);
        enumHashMap1.put(PIBRHdrReferenceTypeValues.PURCHASE_ORDER_NUMBER, ReferenceType.PurchaseOrderNumber);
        enumHashMap1.put(PIBRHdrReferenceTypeValues.SHIPPER_REFERENCE_NUMBER, ReferenceType.ShipperReferenceNumber);
        enumHashMap1.put(PIBRHdrReferenceTypeValues.CANADIAN_CARGO_CONTROL_NUMBER, ReferenceType.CanadianCargoControlNumber);
        enumHashMap1.put(PIBRHdrReferenceTypeValues.UNIQUE_CONSIGNMENT_NUMBER, ReferenceType.UniqueConsignmentNumber);
        enumHashMap1.put(PIBRHdrReferenceTypeValues.CONSIGNEE_ORDER_NUMBER, ReferenceType.ConsigneeOrderNumber);
        enumHashMap1.put(PIBRHdrReferenceTypeValues.EXPORTERS_REFERENCE_NUMBER, ReferenceType.ExportersReferenceNumber);
        enumHashMap1.put(PIBRHdrReferenceTypeValues.GOVT_ASSIGNED_IDENTIFIER, ReferenceType.GovtAssignedIdentifier);
        enumHashMap1.put(PIBRHdrReferenceTypeValues.INVOICE_NUMBER, ReferenceType.InvoiceNumber);
        enumHashMap1.put(PIBRHdrReferenceTypeValues.INTERNAL_TRANSACTION_NUMBER, ReferenceType.InternalTransactionNumber);
        enumHashMap1.put(PIBRHdrReferenceTypeValues.SHIPMENT_ID, ReferenceType.ShipmentID);
        enumHashMap1.put(PIBRHdrReferenceTypeValues.INTTRA_REFERENCE_NUMBER, ReferenceType.INTTRAReferenceNumber);


        enumHashMap1.put(PIBCHdrReferenceTypeValues.FREIGHT_TARIFF_NUMBER, ReferenceType.FreightTariffNumber);
        enumHashMap1.put(PIBCHdrReferenceTypeValues.CONTRACT_PARTY_REFERENCE_NUMBER, ReferenceType.ContractPartyReferenceNumber);
        enumHashMap1.put(PIBCHdrReferenceTypeValues.OUTBOUND_BOOKING_AGENT_REF_NUMBER, ReferenceType.OutboundBookingAgentRefNumber);
        enumHashMap1.put(PIBCHdrReferenceTypeValues.VEHICLE_IDENTIFICATION_NUMBER, ReferenceType.VehicleIdentificationNumber);
        enumHashMap1.put(PIBCHdrReferenceTypeValues.CONSIGNEE_REFERENCE_NUMBER, ReferenceType.ConsigneeReferenceNumber);
        enumHashMap1.put(PIBCHdrReferenceTypeValues.BILL_OF_LADING_NUMBER, ReferenceType.BillOfLadingNumber);
        enumHashMap1.put(PIBCHdrReferenceTypeValues.BOOKING_NUMBER, ReferenceType.BookingNumber);
        enumHashMap1.put(PIBCHdrReferenceTypeValues.CONTRACT_NUMBER, ReferenceType.ContractNumber);
        enumHashMap1.put(PIBCHdrReferenceTypeValues.EXPORT_LICENSE_NUMBER, ReferenceType.ExportLicenseNumber);
        enumHashMap1.put(PIBCHdrReferenceTypeValues.FREIGHT_FORWARDER_REF_NUMBER, ReferenceType.FreightForwarderRefNumber);
        enumHashMap1.put(PIBCHdrReferenceTypeValues.CONTRACT_LINE_ITEM_NUMBER, ReferenceType.ContractLineItemNumber);
        enumHashMap1.put(PIBCHdrReferenceTypeValues.PURCHASE_ORDER_NUMBER, ReferenceType.PurchaseOrderNumber);
        enumHashMap1.put(PIBCHdrReferenceTypeValues.SHIPPER_REFERENCE_NUMBER, ReferenceType.ShipperReferenceNumber);
        enumHashMap1.put(PIBCHdrReferenceTypeValues.CANADIAN_CARGO_CONTROL_NUMBER, ReferenceType.CanadianCargoControlNumber);
        enumHashMap1.put(PIBCHdrReferenceTypeValues.UNIQUE_CONSIGNMENT_NUMBER, ReferenceType.UniqueConsignmentNumber);
        enumHashMap1.put(PIBCHdrReferenceTypeValues.CARRIER_SOURCE_BOOKING_NUMBER, ReferenceType.CarrierSourceBookingNumber);
        enumHashMap1.put(PIBCHdrReferenceTypeValues.LOCAL_BOOKING_NUMBER, ReferenceType.LocalBookingNumber);
        enumHashMap1.put(PIBCHdrReferenceTypeValues.CONTAINER_RELEASE_NUMBER, ReferenceType.ContainerReleaseNumber);
        enumHashMap1.put(PIBCHdrReferenceTypeValues.INTTRA_REFERENCE_NUMBER, ReferenceType.INTTRAReferenceNumber);

        enumHashMap1.put(PIBRLegDateTypeValues.ESTIMATED_ARRIVAL_DATE, LocationDateType.EstimatedArrivalDate);
        enumHashMap1.put(PIBRLegDateTypeValues.ESTIMATED_DEPARTURE_DATE, LocationDateType.EstimatedDepartureDate);

        enumHashMap1.put(PIBRHdrLocDateTypeValues.BL_RELEASE_DATE, LocationDateType.BLReleaseDate);
        enumHashMap1.put(PIBRHdrLocDateTypeValues.EARLIEST_DEPARTURE_DATE, LocationDateType.EarliestDepartureDate);
        enumHashMap1.put(PIBRHdrLocDateTypeValues.LATEST_DELIVERY_DATE, LocationDateType.LatestDeliveryDate);

        enumHashMap1.put(PIBCLegDateTypeValues.ESTIMATED_ARRIVAL_DATE, LocationDateType.EstimatedArrivalDate);
        enumHashMap1.put(PIBCLegDateTypeValues.ESTIMATED_DEPARTURE_DATE, LocationDateType.EstimatedDepartureDate);
        enumHashMap1.put(PIBCLegDateTypeValues.CLOSING_DATE, LocationDateType.ClosingDate);

        enumHashMap1.put(PIBCHdrLocDateTypeValues.AMS_FILING_DUE_DATE, LocationDateType.AMSFilingDueDate);
        enumHashMap1.put(PIBCHdrLocDateTypeValues.ESTIMATED_ARRIVAL_DATE, LocationDateType.EstimatedArrivalDate);

        // HeaderPartyType
        enumHashMap1.put(PIBRHdrPartyTypeValues.CARRIER, PartyRole.Carrier);
        enumHashMap1.put(PIBRHdrPartyTypeValues.CONSIGNEE, PartyRole.Consignee);
        enumHashMap1.put(PIBRHdrPartyTypeValues.CONTRACT_PARTY, PartyRole.ContractParty);
        enumHashMap1.put(PIBRHdrPartyTypeValues.FORWARDER, PartyRole.Forwarder);
        enumHashMap1.put(PIBRHdrPartyTypeValues.FREIGHT_PAYER, PartyRole.FreightPayer);
        enumHashMap1.put(PIBRHdrPartyTypeValues.BOOKER, PartyRole.Booker);
        enumHashMap1.put(PIBRHdrPartyTypeValues.REQUESTOR, PartyRole.Requestor);
        enumHashMap1.put(PIBRHdrPartyTypeValues.SHIPPER, PartyRole.Shipper);
        enumHashMap1.put(PIBRHdrPartyTypeValues.MESSAGE_RECIPIENT, PartyRole.MessageRecipient);
        enumHashMap1.put(PIBRHdrPartyTypeValues.MAIN_NOTIFY_PARTY, PartyRole.MainNotifyParty);
        enumHashMap1.put(PIBRHdrPartyTypeValues.FIRST_ADDITIONAL_NOTIFY_PARTY, PartyRole.FirstAdditionalNotifyParty);
        enumHashMap1.put(PIBRHdrPartyTypeValues.SECOND_ADDITIONAL_NOTIFY_PARTY, PartyRole.SecondAdditionalNotifyParty);
        enumHashMap1.put(PIBRHdrPartyTypeValues.EXPORTER, PartyRole.Exporter);
        enumHashMap1.put(PIBRHdrPartyTypeValues.ULTIMATE_CONSIGNEE, PartyRole.UltimateConsignee);
        enumHashMap1.put(PIBRHdrPartyTypeValues.SHIP_FROM_DOOR, PartyRole.ShipFrom);
        enumHashMap1.put(PIBRHdrPartyTypeValues.SHIP_TO_DOOR, PartyRole.ShipTo);
        enumHashMap1.put(PIBRHdrPartyTypeValues.SHIP_AGENT_PARTY, PartyRole.ShipAgentParty);

        //PIBCPendingReasonTypeValues
        enumHashMap1.put(PIBCPendingReasonTypeValues.CHARGE_VERIFICATION, BCPendingReasonType.ChargeVerification);
        enumHashMap1.put(PIBCPendingReasonTypeValues.EQUIPMENT_AVAILABILITY_VERIFICATION, BCPendingReasonType.EquipmentAvailabilityVerification);
        enumHashMap1.put(PIBCPendingReasonTypeValues.HAZARDOUS_COMMODITY_VERIFICATION, BCPendingReasonType.HazardousCommodityVerification);
        enumHashMap1.put(PIBCPendingReasonTypeValues.SLOTS_AVAILABILITY_VERIFICATION, BCPendingReasonType.SlotsAvailabilityVerification);

    }

    public  <T> T getEnumObject(Enum<?> key) {
        if(key != null && !enumClassList.contains(key.getClass())) {
            throw new RuntimeException("EnumMapping missing for the class : " + key.getClass().getName());
        }
        return (T) enumHashMap1.getOrDefault(key, null);
    }
}

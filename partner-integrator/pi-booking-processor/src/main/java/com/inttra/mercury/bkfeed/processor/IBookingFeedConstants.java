package com.inttra.mercury.bkfeed.processor;

public interface IBookingFeedConstants {

    public static String EXPORT_BC_CONTENT_SCHEMA_VERSION = "1.0";

    public static String EXPORT_BC_BK_CURRENT_VERSION_IDENTIFIER = "CurrentVersionIdentifier";

    public static String EXPORT_BC_BK_INTTRAREFERENCE = "INTTRAReference";

    public static String EXPORT_BC_BK_INTTRA_COMPANY_ID = "INTTRACompanyID";
    public static String BK_HARM_BOOKING_STATUS_REQUEST = "Request";

    public static String BK_HARM_BOOKING_STATUS_AMEND = "Amend";

    public static String BK_HARM_BOOKING_STATUS_CANCEL = "Cancel";

    public static String EXPORT_BC_BK_HARM_BOOKING_CONFIRMATION = "BookingConfirmation";

    public static String EXPORT_BC_BK_HARM_BOOKING_PENDING = "BookingPending";

    public static String EXPORT_BC_BK_HARM_BOOKING_REPLACE = "BookingReplace";

    public static String EXPORT_BC_BK_HARM_BOOKING_DECLINATION = "BookingDeclination";

    public static String EXPORT_BC_BK_HARM_RESPONSE_TYPE_ACCEPTED = "Accepted";

    public static String EXPORT_BC_BK_HARM_RESPONSE_TYPE_CONDITIONALLY_ACCEPTED = "ConditionallyAccepted";

    public static String EXPORT_BC_BK_HARM_DOOR_TO_DOOR = "DoorToDoor";

    public static String EXPORT_BC_BK_HARM_DOOR_TO_PORT = "DoorToPort";

    public static String EXPORT_BC_BK_HARM_PORT_TO_PORT = "PortToPort";

    public static String EXPORT_BC_BK_HARM_PORT_TO_DOOR = "PortToDoor";

    public static String EXPORT_BC_BK_HARM_MANIFEST_CARRIER = "Carrier";

    public static String EXPORT_BC_BK_HARM_MANIFEST_NOT_CARRIER = "NotCarrier";

    public static String EXPORT_BC_BK_HARM_EQUIPMENT_AVAILABILITY_VERIFICATION = "EquipmentAvailabilityVerification";

    public static String EXPORT_BC_BK_HARM_HAZARDOUS_COMMODITY_VERIFICATION = "HazardousCommodityVerification";

    public static String EXPORT_BC_BK_HARM_CHARGE_VERIFICATION = "ChargeVerification";

    public static String EXPORT_BC_BK_HARM_SLOTS_AVAILABILITY_VERIFICATION = "SlotsAvailabilityVerification";

    public static String EXPORT_BC_BK_HARM_DOCUMENTATION = "Documentation";

    public static String EXPORT_BC_BK_HARM_CONTAINERS_ROLLED = "ContainersRolled";

    public static String EXPORT_BC_BK_HARM_PER_CONTAINER_RELEASE = "PerContainerRelease";

    public static String EXPORT_BC_BK_HARM_COMMENTS_CARRIER_COMMODITY_SUMMARY = "CarrierCommoditySummary";

    public static String EXPORT_BC_BK_HARM_COMMENTS_CUSTOMER_CHANGE_SUMMARY = "CustomerChangeSummary";

    public static String EXPORT_BC_BK_HARM_COMMENTS_CARRIER_REASON_FOR_CHANGE = "CarrierReasonForChange";

    public static String EXPORT_BC_BK_HARM_COMMENTS_CARRIER_TERMS_AND_CONDITIONS = "CarrierTermsAndConditions";

    public static String EXPORT_BC_BK_HARM_COMMENTS_CARRIER_HAZARDOUS_SUMMARY = "CarrierHazardousSummary";

    public static String EXPORT_BC_BK_HARM_COMMENTS_VESSEL_RATE_OF_EXCHANGE = "VesselRateOfExchange";

    public static String EXPORT_BC_BK_HARM_COMMENTS_GENERAL_COMMENTS = "GeneralComments";

    public static String EXPORT_BC_BK_HARM_CHARGES_ADDITIONAL = "Additional";

    public static String EXPORT_BC_BK_HARM_CHARGES_OCEAN_FREIGHT = "OceanFreight";

    public static String EXPORT_BC_BK_HARM_CHARGES_DESTINATION_HAULAGE = "DestinationHaulage";

    public static String EXPORT_BC_BK_HARM_CHARGES_DESTINATION_TERMINAL_HANDLING = "DestinationTerminalHandling";

    public static String EXPORT_BC_BK_HARM_CHARGES_ORIGIN_TERMINAL_HANDLING = "OriginTerminalHandling";

    public static String EXPORT_BC_BK_HARM_CHARGES_ORIGIN_HAULAGE = "OriginHaulage";

    public static String EXPORT_BC_BK_HARM_CHARGES_REFERENCE_CHARGE_NOTE = "ChargeNote";

    public static String EXPORT_BC_BK_HARM_CHARGES_ALL_CHARGES = "AllCharges";

    public static String EXPORT_BC_BK_HARM_DATE_FORMAT_CCYYMMDD = "CCYYMMDD";

    public static String EXPORT_BC_BK_HARM_DATE_FORMAT_CCYYMMDDHHMM = "CCYYMMDDHHMM";

    public static String EXPORT_BC_BK_HARM_DATE_FORMAT_CCYYMMDDHHMMSS = "CCYYMMDDHHMMSS";

    public static String EXPORT_BC_BK_HARM_TRANSACTION_TYPE_MESSAGE_DATE = "MessageDate";

    public static String EXPORT_BC_BK_HARM_TRANSACTION_TYPE_SI_DUE_DATE = "SIDueDate";

    public static String EXPORT_BC_BK_HARM_TRANSACTION_TYPE_CREATION_DATE = "CreationDate";

    public static String EXPORT_BC_BK_HARM_LOCATION_COUNTRY_CODE = "ISO";

    public static String EXPORT_BC_BK_HARM_EQUIPMENT_CODE_ISO = "ISO";

    public static String EXPORT_BC_BK_HARM_UNLOC = "UNLOC";

    public static String EXPORT_BC_BK_HARM_ESTIMATED_DEPARTURE_DATE = "EstimatedDepartureDate";

    public static String EXPORT_BC_BK_HARM_ESTIMATED_ARRIVAL_DATE = "EstimatedArrivalDate";

    public static String EXPORT_BC_BK_HARM_CLOSING_DATE = "ClosingDate";

    public static String EXPORT_BC_BK_HARM_AMS_FILING_DUE_DATE = "AMSFilingDueDate";

    public static String EXPORT_BC_BK_HARM_LOCATION_LAST_NON_US_PORT = "LastNonUSPort";

    public static String EXPORT_BC_BK_HARM_LOCATION_FIRST_US_PORT = "FirstUSPort";

    public static String EXPORT_BC_BK_HARM_LOCATION_FIRST_FOREIGN_PORT_OF_ACCEPTANCE = "FirstForeignPortOfAcceptance";

    public static String EXPORT_BC_BK_HARM_LOCATION_FINAL_PORT_FOR_AMSDOCUMENTATION = "FinalPortForAMSDocumentation";

    public static String EXPORT_BC_BK_HARM_REFERENCES_EXPORT_LICENSE_NUMBER = "ExportLicenseNumber";

    public static String EXPORT_BC_BK_HARM_REFERENCE_STOCK_KEEPING_UNIT = "StockKeepingUnit";

    public static String EXPORT_BC_BK_HARM_REFERENCES_VEHICLE_IDENTIFICATION_NUMBER = "VehicleIdentificationNumber";

    public static String EXPORT_BC_BK_HARM_REFERENCES_PURCHASE_ORDER_NUMBER = "PurchaseOrderNumber";

    public static String EXPORT_BC_BK_HARM_REFERENCES_CANADIAN_CARGO_CONTROL_NUMBER = "CanadianCargoControlNumber";

    public static String EXPORT_BC_BK_HARM_REFERENCES_UNIQUE_CONSIGNMENT_NUMBER = "UniqueConsignmentNumber";

    public static String EXPORT_BC_BK_HARM_REFERENCE_CUSTOMER_LOAD_REFERENCE = "CustomerLoadReference";

    public static String EXPORT_BC_BK_HARM_REFERENCES_FREIGHT_TARIFF_NUMBER = "FreightTariffNumber";

    public static String EXPORT_BC_BK_HARM_REFERENCES_CONTRACT_PARTY_REFERENCE_NUMBER = "ContractPartyReferenceNumber";

    public static String EXPORT_BC_BK_HARM_REFERENCES_OUTBOUND_BOOKING_AGENT_REF_NUMBER = "OutboundBookingAgentRefNumber";

    public static String EXPORT_BC_BK_HARM_REFERENCES_CARRIER_SOURCE_BOOKING_NUMBER = "CarrierSourceBookingNumber";

    public static String EXPORT_BC_BK_HARM_REFERENCES_CONSIGNEE_REFERENCE_NUMBER = "ConsigneeReferenceNumber";

    public static String EXPORT_BC_BK_HARM_REFERENCES_BILL_OF_LADING_NUMBER = "BillOfLadingNumber";

    public static String EXPORT_BC_BK_HARM_REFERENCES_BOOKING_NUMBER = "BookingNumber";

    public static String EXPORT_BC_BK_HARM_REFERENCES_LOCAL_BOOKING_NUMBER = "LocalBookingNumber";

    public static String EXPORT_BC_BK_HARM_REFERENCES_CONTRACT_NUMBER = "ContractNumber";

    public static String EXPORT_BC_BK_HARM_REFERENCES_FREIGHT_FORWARDER_REF_NUMBER = "FreightForwarderRefNumber";

    public static String EXPORT_BC_BK_HARM_REFERENCES_CONTRACT_LINE_ITEM_NUMBER = "ContractLineItemNumber";

    public static String EXPORT_BC_BK_HARM_REFERENCES_SHIPPER_REFERENCE_NUMBER = "ShipperReferenceNumber";

    public static String EXPORT_BC_BK_HARM_REFERENCES_CONTAINER_RELEASE_NUMBER = "ContainerReleaseNumber";

    public static String EXPORT_BC_BK_HARM_REFERENCES_INTTRA_REFERENCE_NUMBER = "INTTRAReference";

    public static String EXPORT_BC_BK_HARM_ROLE_BOOKING_OFFICE = "BookingOffice";

    public static String EXPORT_BC_BK_HARM_ROLE_CARRIER = "Carrier";

    public static String EXPORT_BC_BK_HARM_ROLE_CONSIGNEE = "Consignee";

    public static String EXPORT_BC_BK_HARM_ROLE_CONTRACT_PARTY = "ContractParty";

    public static String EXPORT_BC_BK_HARM_ROLE_FORWARDER = "Forwarder";

    public static String EXPORT_BC_BK_HARM_ROLE_FREIGHT_PAYER = "FreightPayer";

    public static String EXPORT_BC_BK_HARM_ROLE_BOOKER = "Booker";

    public static String EXPORT_BC_BK_HARM_ROLE_SHIPPER = "Shipper";

    public static String EXPORT_BC_BK_HARM_ROLE_MESSAGE_RECIPIENT = "MessageRecipient";

    public static String EXPORT_BC_BK_HARM_ROLE_MAIN_NOTIFY_PARTY = "MainNotifyParty";

    public static String EXPORT_BC_BK_HARM_ROLE_FIRST_ADDITIONAL_NOTIFY_PARTY = "FirstAdditionalNotifyParty";

    public static String EXPORT_BC_BK_HARM_ROLE_SECOND_ADDITIONAL_NOTIFY_PARTY = "SecondAdditionalNotifyParty";

    public static String EXPORT_BC_BK_HARM_TRANSPORT_PRE_CARRIAGE = "PreCarriage";

    public static String EXPORT_BC_BK_HARM_TRANSPORT_MAIN_CARRIAGE = "MainCarriage";

    public static String EXPORT_BC_BK_HARM_TRANSPORT_ON_CARRIAGE = "OnCarriage";

    public static String EXPORT_BC_BK_HARM_TRANSPORT_MODE_MARITIME_TRANSPORT = "MaritimeTransport";

    public static String EXPORT_BC_BK_HARM_TRANSPORT_MODE_RAIL_TRANSPORT = "RailTransport";

    public static String EXPORT_BC_BK_HARM_TRANSPORT_MODE_ROAD_TRANSPORT = "RoadTransport";

    public static String EXPORT_BC_BK_HARM_TRANSPORT_MODE_INLANDWATER_TRANSPORT = "InlandWaterTransport";

    public static String EXPORT_BC_BK_HARM_TRANSPORT_MODE_RAIL_WATER_TRANSPORT = "Rail-WaterTransport";

    public static String EXPORT_BC_BK_HARM_TRANSPORT_MODE_ROAD_WATER_TRANSPORT = "Road-WaterTransport";

    public static String EXPORT_BC_BK_HARM_TRANSPORT_MODE_RAIL_ROAD_TRANSPORT = "Rail-RoadTransport";

    public static String EXPORT_BC_BK_HARM_TRANSPORT_MEAN_CONTAINER_SHIP = "ContainerShip";

    public static String EXPORT_BC_BK_HARM_TRANSPORT_MEAN_SHIP = "Ship";

    public static String EXPORT_BC_BK_HARM_TRANSPORT_MEAN_OCEAN_VESSEL = "OceanVessel";

    public static String EXPORT_BC_BK_HARM_TRANSPORT_MEAN_BARGE = "Barge";

    public static String EXPORT_BC_BK_HARM_TRANSPORT_MEAN_RAIL = "Rail";

    public static String EXPORT_BC_BK_HARM_TRANSPORT_MEAN_ROAD = "Road";

    public static String EXPORT_BC_BK_HARM_TRANSPORT_MEAN_BULK_CARRIER = "BulkCarrier";

    public static String EXPORT_BC_BK_HARM_TRANSPORT_MEAN_FEEDER_VESSEL = "FeederVessel";

    public static String EXPORT_BC_BK_HARM_TRANSPORT_MEAN_RAIL_OR_ROAD = "RailOrRoad";

    public static String EXPORT_BC_BK_HARM_EQUIPMENT_HAULAGE_ARRANGEMENT_CARRIER_CARRIER = "CarrierCarrier";

    public static String EXPORT_BC_BK_HARM_EQUIPMENT_HAULAGE_ARRANGEMENT_CARRIER_MERCHANT = "CarrierMerchant";

    public static String EXPORT_BC_BK_HARM_EQUIPMENT_HAULAGE_ARRANGEMENT_MERCHANT_CARRIER = "MerchantCarrier";

    public static String EXPORT_BC_BK_HARM_EQUIPMENT_HAULAGE_ARRANGEMENT_MERCHANT_MERCHANT = "MerchantMerchant";

    public static String EXPORT_BC_BK_HARM_EQUIPMENT_HAULAGE_SHIP_FROM_DOOR = "ShipFromDoor";

    public static String EXPORT_BC_BK_HARM_EQUIPMENT_HAULAGE_SHIP_TO_DOOR = "ShipToDoor";

    public static String EXPORT_BC_BK_HARM_EQUIPMENT_HAULAGE_INTERMEDIATE_STOP_OFF = "IntermediateStopOff";

    public static String EXPORT_BC_BK_HARM_EQUIPMENT_HAULAGE_EMPTY_PICK_UP = "EmptyPickUp";

    public static String EXPORT_BC_BK_HARM_EQUIPMENT_HAULAGE_FULL_DROP_OFF = "FullDropOFF";

    public static String EXPORT_BC_BK_HARM_EQUIPMENT_HAULAGE_DATE_TYPE_EMPTY_POSITIONING_DATE = "EmptyPositioningDate";

    public static String EXPORT_BC_BK_HARM_EQUIPMENT_HAULAGE_DATE_TYPE_FULL_PICK_UP_DATE_TIME = "FullPickUpDateTime";

    public static String EXPORT_BC_BK_HARM_EQUIPMENT_HAULAGE_DATE_TYPE_ESTIMATED_DOOR_DELIVERY_DATE = "EstimatedDoorDeliveryDate";

    public static String EXPORT_BC_BK_HARM_EQUIPMENT_HAULAGE_DATE_TYPE_EARLIEST_DROP_OFF_DATE = "EarliestDropOffDate";

    public static String EXPORT_BC_BK_HARM_EQUIPMENT_HAULAGE_DATE_TYPE_CLOSING_DATE = "ClosingDate";

    public static String EXPORT_BC_BK_HARM_EQUIPMENT_HAULAGE_DATE_TYPE_EMPTY_PICKUP_DATE = "EmptyPickUpDate";

    public static String EXPORT_BC_BK_HARM_EQUIPMENT_HAULAGE_DATE_TYPE_STOP_OFF_POSITIONING_DATE = "StopOffPositioningDate";

    public static String EXPORT_BC_BK_HARM_EQUIPMENT_METER = "Meter";

    public static String EXPORT_BC_BK_HARM_EQUIPMENT_FEET = "Feet";

    public static String EXPORT_BC_BK_HARM_EQUIPMENT_NET_WEIGHT_KGM = "KGM";

    public static String EXPORT_BC_BK_HARM_EQUIPMENT_NET_WEIGHT_LBR = "LBR";

    public static String EXPORT_BC_BK_HARM_MTQ = "MTQ";

    public static String EXPORT_BC_BK_HARM_FTQ = "FTQ";

    public static String EXPORT_BC_BK_HARM_EQUIPMENT_ABOVE_DECK = "AboveDeck";

    public static String EXPORT_BC_BK_HARM_EQUIPMENT_BELOW_DECK = "BelowDeck";

    public static String EXPORT_BC_BK_HARM_TRUE = "True";

    public static String EXPORT_BC_BK_HARM_FALSE = "False";

    public static String EXPORT_BC_BK_HARM_FCLFCL = "FCL/FCL";

    public static String EXPORT_BC_BK_HARM_FCLLCL = "FCL/LCL";

    public static String EXPORT_BC_BK_HARM_SHIPPER_SUPPLIED = "ShipperSupplied";

    public static String EXPORT_BC_BK_HARM_CARRIER_SUPPLIED = "CarrierSupplied";

    public static String EXPORT_BC_BK_HARM_EQUIPMENT_COMMENTS = "EquipmentComments";

    public static String EXPORT_BC_BK_HARM_EQUIPMENT_PERCENT_HUMIDITY_PERCENT_OF_MOISTURE_IN_AIR = "PercentOfMoistureInAir";

    public static String EXPORT_BC_BK_HARM_GAS_PERCENT = "Percent";

    public static String EXPORT_BC_BK_HARM_TEMP_CEL = "CEL";

    public static String EXPORT_BC_BK_HARM_TEMP_FAH = "FAH";

    public static String EXPORT_BC_BK_HARM_VENT_SETTING_OPEN = "Open";

    public static String EXPORT_BC_BK_HARM_VENT_SETTING_CLOSED = "Closed";

    public static String EXPORT_BC_BK_HARM_GAS_NITROGEN = "Nitrogen";

    public static String EXPORT_BC_BK_HARM_GAS_OXYGEN = "Oxygen";

    public static String EXPORT_BC_BK_HARM_GAS_CARBON_DIOXIDE = "CarbonDioxide";

    public static String EXPORT_BC_BK_HARM_CBM = "CBM";

    public static String EXPORT_BC_BK_HARM_CBF = "CBF";

    public static String EXPORT_BC_BK_HARM_REEFER_SUBCONTRACTOR = "ReeferSubcontractor";

    public static String EXPORT_BC_BK_HARM_PARTY_IDENTIFIER_INTTRA_COMPANY_ID = "INTTRACompanyID";

    public static String EXPORT_BC_BK_HARM_PARTY_CONTACT_INFORMATION_CONTACT = "InformationContact";

    public static String EXPORT_BC_BK_HARM_PARTY_CONTACT_ALTERNATE_CONTACT = "AlternateContact";

    public static String EXPORT_BC_BK_HARM_PARTY_CONTACT_NOTIFICATION_CONTACT = "NotificationContact";

    public static String EXPORT_BC_BK_HARM_PARTY_IDENTIFIER_PASS_THROUGH_CODE = "PassThroughCode";

    public static String EXPORT_BC_BK_HARM_PARTY_IDENTIFIER_DUNS_NUMBER = "DUNSNumber";

    public static String EXPORT_BC_BK_HARM_CARGO_SCHEDB = "SchedB";

    public static String EXPORT_BC_BK_HARM_CARGO_WCO = "WCO";

    public static String EXPORT_BC_BK_HARM_GREAT_DANGER = "GreatDanger";

    public static String EXPORT_BC_BK_HARM_MEDIUM_DANGER = "MediumDanger";

    public static String EXPORT_BC_BK_HARM_MINOR_DANGER = "MinorDanger";

    public static String EXPORT_BC_BK_HARM_NOT_MARINE_POLLUTANT = "NotMarinePollutant";

    public static String EXPORT_BC_BK_HARM_MARINE_POLLUTANT = "MarinePollutant";

    public static String EXPORT_BC_BK_HARM_SEVERE_MARINE_POLLUTANT = "SevereMarinePollutant";

    public static String EXPORT_BC_BK_HARM_SOLID = "Solid";

    public static String EXPORT_BC_BK_HARM_LIQUID = "Liquid";

    public static String EXPORT_BC_BK_HARM_GAS = "Gas";

    public static String EXPORT_BC_BK_HARM_MEGA_BECQUERELS = "MegaBecquerels";

    public static String EXPORT_BC_BK_HARM_PERCANTAGE_OF_ACIDVS_WATER = "PercentageOfAcidvsWater";

    public static String EXPORT_BR_BK_HARM_BOOKING_STATUS_REQUEST = "Request";

    public static String EXPORT_BR_BK_HARM_BOOKING_STATUS_AMEND = "Amend";

    public static String EXPORT_BR_BK_HARM_BOOKING_STATUS_CANCEL = "Cancel";

    public static String EXPORT_BR_CONTENT_SCHEMA_VERSION = "1.0";// as
    // specified
    // in mapping
    // sheet.

    public static String EXPORT_BR_DATE_FORMAT_CCYYMMDD = "CCYYMMDD";

    public static String EXPORT_BR_DATE_FORMAT_CCYYMMDDHHMM = "CCYYMMDDHHMM";

    public static String EXPORT_BR_DATE_FORMAT_CCYYMMDDHHMMSS = "CCYYMMDDHHMMSS";

    public static String EXPORT_BR_BK_HARM_MOVE_TYPE_DOORTODOOR = "DoorToDoor";

    public static String EXPORT_BR_BK_HARM_MOVE_TYPE_DOORTOPORT = "DoorToPort";

    public static String EXPORT_BR_BK_HARM_MOVE_TYPE_PORTTODOOR = "PortToDoor";

    public static String EXPORT_BR_BK_HARM_MOVE_TYPE_PORTTOPORT = "PortToPort";

    public static String EXPORT_BR_BK_HARM_SERVICE_TYPE_FCLFCL = "FCLFCL";

    public static String EXPORT_BR_BK_HARM_SERVICE_TYPE_LCLLCL = "LCLLCL";

    public static String EXPORT_BR_BK_HARM_COUNTRY_CODE_ISO = "ISO";

    public static String EXPORT_BR_BK_HARM_LOCATION_IDENTIFIER_CODE = "UNLOC";

    public static String EXPORT_BR_BK_HARM_COMMENTS_CUSTOMER_COMMENTS = "CustomerComments";
    public static String EXPORT_BR_BK_HARM_COMMENTS_GENERAL_COMMENTS = "GeneralComments";

    public static String EXPORT_BR_BK_HARM_COMMENTS_ROUTING_INSTRUCTION = "RoutingInstructions";

    public static String EXPORT_BR_BK_HARM_GROSS_VOLUME_UOM_TYPE_FTQ = "FTQ";

    public static String EXPORT_BR_BK_HARM_GROSS_VOLUME_UOM_TYPE_CBM = "CBM";

    public static String EXPORT_BR_BK_HARM_GROSS_VOLUME_UOM_TYPE_CFT = "CFT";

    public static String EXPORT_BR_BK_HARM_GROSS_VOLUME_UOM_TYPE_MTQ = "MTQ";

    public static String EXPORT_BR_BK_HARM_GROSS_WEIGHT_UOM_TYPE_KGM = "KGM";

    public static String EXPORT_BR_BK_HARM_GROSS_WEIGHT_UOM_TYPE_LBR = "LBR";

    public static String EXPORT_BR_BK_HARM_GROSS_WEIGHT_UOM_TYPE_LBS = "LBS";

    public static String EXPORT_BR__BK_HARM_TRUE = "True";

    public static String EXPORT_BR__BK_HARM_FALSE = "False";

    public static String EXPORT_BR_LOCATION_DATE_ESTIMATED_DEPARTURE_DATE = "EstimatedDepartureDate";

    public static String EXPORT_BR_LOCATION_DATE_ESTIMATED_ARRIVAL_DATE = "EstimatedArrivalDate";

    public static String EXPORT_BR_LOCATION_DATE_BL_RELEASE_DATE = "BLReleaseDate";

    public static String EXPORT_BR_BK_HARM_PAYMENT_TERM_COLLECT = "Collect";

    public static String EXPORT_BR_BK_HARM_PAYMENT_TERM_PREPAID = "PrePaid";

    public static String EXPORT_BR_BK_HARM_PAYMENT_TERM_PAYABLE_ELSEWHERE = "PayableElsewhere";

    public static String EXPORT_BR_BK_HARM_PAYMENT_TERM_THIRD_PARTY_TO_PAY = "ThirdPartyToPay";


    public static String EXPORT_BR_BK_HARM_CHARGE_TYPE_ADDITIONAL = "Additional";

    public static String EXPORT_BR_BK_HARM_CHARGE_TYPE_ALL_CHARGES = "AllCharges";

    public static String EXPORT_BR_BK_HARM_CHARGE_TYPE_OCEAN_FREIGHT = "OceanFreight";

    public static String EXPORT_BR_BK_HARM_CHARGE_TYPE_DESTINATION_HAULAGE = "DestinationHaulage";

    public static String EXPORT_BR_BK_HARM_CHARGE_TYPE_DESTINATION_TERMINAL_HANDLING = "DestinationTerminalHandling";

    public static String EXPORT_BR_BK_HARM_CHARGE_TYPE_ORIGIN_HAULAGE = "OriginHaulage";

    public static String EXPORT_BR_BK_HARM_CHARGE_TYPE_ORIGIN_TERMINAL_HANDLING = "OriginTerminalHandling";

    public static String EXPORT_BR_BK_HARM_CHARGE_PARTY_ROLE_CARRIER = "Carrier";

    public static String EXPORT_BR_BK_HARM_CHARGE_PARTY_ROLE_BOOKER = "Booker";

    public static String EXPORT_BR_BK_HARM_CHARGE_PARTY_ROLE_SHIPPER = "Shipper";

    public static String EXPORT_BR_BK_HARM_CHARGE_PARTY_ROLE_FORWARDER = "Forwarder";

    public static String EXPORT_BR_BK_HARM_CHARGE_PARTY_ROLE_CONSIGNEE = "Consignee";

    public static String EXPORT_BR_BK_HARM_CHARGE_PARTY_ROLE_CONTRACT_PARTY = "ContractParty";

    public static String EXPORT_BR_BK_HARM_CHARGE_PARTY_ROLE_MAIN_NOTIFY_PARTY = "MainNotifyParty";

    public static String EXPORT_BR_BK_HARM_CHARGE_PARTY_ROLE_FREIGHT_PAYER = "FreightPayer";

    public static String EXPORT_BR_BK_HARM_CHARGE_PARTY_ROLE_REQUESTOR = "Requestor";
    public static String EXPORT_BR_BK_HARM_PARTY_IDENTFIER_DUNS_NUMBER = "DUNSNumber";
    public static String EXPORT_BR_BK_HARM_PARTY_IDENTIFIER_PASS_THROUGH_CODE = "PassThroughCode";
    public static String EXPORT_BR_BK_HARM_PARTY_IDENTIFIER_INTTRA_COMPANY_ID = "INTTRACompanyID";
    public static String EXPORT_BR_BK_HARM_MANIFEST_FILING_STATUS_CARRIER = "Carrier";
    public static String EXPORT_BR_BK_HARM_MANIFEST_FILING_STATUS_NOT_CARRIER = "NotCarrier";
    public static String EXPORT_BR_BK_HARM_REFERENCES_FREIGHT_TARIFF_NUMBER = "FreightTariffNumber";
    public static String EXPORT_BR_BK_HARM_REFERENCES_CONTRACT_PARTY_REFERNCE_NUMBER = "ContractPartyReferenceNumber";
    public static String EXPORT_BR_BK_HARM_REFERENCES_BOOKING_AGENT_REF_NUMBER = "OutboundBookingAgentRefNumber";
    public static String EXPORT_BR_BK_HARM_REFERENCES_VEHICLE_IDENTIFICATION_NUMBER = "VehicleIdentificationNumber";
    public static String EXPORT_BR_BK_HARM_REFERENCES_CONSIGNEE_REFERENCE_NUMBER = "ConsigneeReferenceNumber";
    public static String EXPORT_BR_BK_HARM_REFERENCES_BILL_OF_LADING_NUMBER = "BillOfLadingNumber";
    public static String EXPORT_BR_BK_HARM_REFERENCES_BOOKING_NUMBER = "BookingNumber";
    public static String EXPORT_BR_BK_HARM_REFERENCES_CONTRACT_NUMBER = "ContractNumber";
    public static String EXPORT_BR_BK_HARM_REFERENCES_EXPORT_LICENSE_NUMBER = "ExportLicenseNumber";
    public static String EXPORT_BR_BK_HARM_REFERENCES_FREIGHT_FORWARDER_REF_NUMBER = "FreightForwarderRefNumber";
    public static String EXPORT_BR_BK_HARM_REFERENCES_CONTRACT_LINE_ITEM_NUMBER = "ContractLineItemNumber";
    public static String EXPORT_BR_BK_HARM_REFERENCES_PURCHASE_ORDER_NUMBER = "PurchaseOrderNumber";
    public static String EXPORT_BR_BK_HARM_REFERENCES_SHIPPER_REFERENCE_NUMBER = "ShipperReferenceNumber";
    public static String EXPORT_BR_BK_HARM_REFERENCES_CANADIAN_CARGO_CONTROL_NUMBER = "CargoControlNumber";
    public static String EXPORT_BR_BK_HARM_REFERENCES_UNIQUE_CONSIGNMENT_NUMBER = "UniqueConsignmentNumber";
    public static String EXPORT_BR_BK_HARM_REFERENCES_CONSGINEE_ORDER_NUMBER = "ConsigneeOrderNumber";
    public static String EXPORT_BR_BK_HARM_REFERENCES_EXPORTERS_REFERENCE_NUMBER = "ExportersReferenceNumber";
    public static String EXPORT_BR_BK_HARM_REFERENCES_GOVT_ASSIGNED_IDENTIFIER = "GovtAssignedIdentifier";
    public static String EXPORT_BR_BK_HARM_REFERENCES_STOCK_KEEPING_UNIT = "StockKeepingUnit";
    public static String EXPORT_BR_BK_HARM_REFERENCES_INVOICE_NUMBER = "InvoiceNumber";
    public static String EXPORT_BR_BK_HARM_REFERENCES_INTERNAL_TRANSACTION_NUMBER = "InternalTransactionNumber";
    public static String EXPORT_BR_BK_HARM_REFERENCES_SHIPMENT_ID = "ShipmentID";
    public static String EXPORT_BR_BK_HARM_REFERENCES_INTTRA_REFERENCE_NUMBER = "INTTRAReferenceNumber";
    public static String EXPORT_BR_BK_HARM_CHARGE_PARTY_LOCATION_PLACE_OF_PAYMENT = "PlaceOfPayment";
    public static String EXPORT_BR_BK_HARM_ROLE_BOOKING_OFFICE = "BookingOffice";
    public static String EXPORT_BR_BK_HARM_ROLE_CARRIER = "Carrier";
    public static String EXPORT_BR_BK_HARM_ROLE_CONSIGNEE = "Consignee";
    public static String EXPORT_BR_BK_HARM_ROLE_CONTRACT_PARTY = "ContractParty";
    public static String EXPORT_BR_BK_HARM_ROLE_FORWARDER = "Forwarder";
    public static String EXPORT_BR_BK_HARM_ROLE_FREIGHT_PAYER = "FreightPayer";
    public static String EXPORT_BR_BK_HARM_ROLE_BOOKER = "Booker";
    public static String EXPORT_BR_BK_HARM_ROLE_SHIPPER = "Shipper";
    public static String EXPORT_BR_BK_HARM_ROLE_MESSAGE_RECIPIENT = "MessageRecipient";
    public static String EXPORT_BR_BK_HARM_ROLE_MAIN_NOTIFY_PARTY = "MainNotifyParty";
    public static String EXPORT_BR_BK_HARM_ROLE_FIRST_ADDITIONAL_NOTIFY_PARTY = "FirstAdditionalNotifyParty";
    public static String EXPORT_BR_BK_HARM_ROLE_SECOND_ADDITIONAL_NOTIFY_PARTY = "SecondAdditionalNotifyParty";
    public static String EXPORT_BR_BK_HARM_ROLE_REQUESTOR_PARTY = "Requestor";
    public static String EXPORT_BR_BK_HARM_ROLE_SHIP_FROM_PARTY = "ShipFrom";
    public static String EXPORT_BR_BK_HARM_ROLE_SHIP_TO_PARTY = "ShipTo";
    public static String EXPORT_BR_BK_HARM_ROLE_ULTIMATE_CONSIGNEE = "UltimateConsignee";
    public static String EXPORT_BR_BK_HARM_ROLE_EXPORTER = "Exporter";
    public static String EXPORT_BR_BK_HARM_ROLE_SHIP_AGENT_PARTY = "ShipAgentParty";
    public static String EXPORT_BR_BK_HARM_PARTY_CONTACT_INFORMATION_CONTACT = "InformationContact";
    public static String EXPORT_BR_BK_HARM_PARTY_CONTACT_ALTERNATE_CONTACT = "AlternateContact";
    public static String EXPORT_BR_BK_HARM_PARTY_CONTACT_NOTIFICATION_CONTACT = "NotificationContact";
    public static String EXPORT_BR_BK_HARM_BL_STATUS_FREIGHTED = "Freighted";
    public static String EXPORT_BR_BK_HARM_BL_STATUS_NOT_FREIGHTED = "NotFreighted";
    public static String EXPORT_BR_BK_HARM_BL_TYPE_BILL_OF_LADING_ORIGINAL = "BillOfLadingOriginal";
    public static String EXPORT_BR_BK_HARM_BL_TYPE_BILL_OF_LADING_COPY = "BillOfLadingCopy";
    public static String EXPORT_BR_BK_HARM_BL_TYPE_SEA_WAY_BILL = "SeaWayBill";
    public static String EXPORT_BR_BK_HARM_TRANSPORT_PRE_CARRIAGE = "PreCarriage";

    public static String EXPORT_BR_BK_HARM_TRANSPORT_MAIN_CARRIAGE = "MainCarriage";

    public static String EXPORT_BR_BK_HARM_TRANSPORT_ON_CARRIAGE = "OnCarriage";

    public static String EXPORT_BR_BK_HARM_TRANSPORT_MODE_MARITIME_TRANSPORT = "MaritimeTransport";

    public static String EXPORT_BR_BK_HARM_TRANSPORT_MODE_RAIL_TRANSPORT = "RailTransport";

    public static String EXPORT_BR_BK_HARM_TRANSPORT_MODE_ROAD_TRANSPORT = "RoadTransport";

    public static String EXPORT_BR_BK_HARM_TRANSPORT_MODE_INLANDWATER_TRANSPORT = "InlandWaterTransport";

    public static String EXPORT_BR_BK_HARM_TRANSPORT_MODE_RAIL_WATER_TRANSPORT = "Rail-WaterTransport";

    public static String EXPORT_BR_BK_HARM_TRANSPORT_MODE_ROAD_WATER_TRANSPORT = "Road-WaterTransport";

    public static String EXPORT_BR_BK_HARM_TRANSPORT_MODE_RAIL_ROAD_TRANSPORT = "Rail-RoadTransport";

    public static String EXPORT_BR_BK_HARM_TRANSPORT_MEAN_CONTAINER_SHIP = "ContainerShip";

    public static String EXPORT_BR_BK_HARM_TRANSPORT_MEAN_SHIP = "Ship";

    public static String EXPORT_BR_BK_HARM_TRANSPORT_MEAN_OCEAN_VESSEL = "OceanVessel";

    public static String EXPORT_BR_BK_HARM_TRANSPORT_MEAN_BARGE = "Barge";

    public static String EXPORT_BR_BK_HARM_TRANSPORT_MEAN_RAIL = "Rail";

    public static String EXPORT_BR_BK_HARM_TRANSPORT_MEAN_ROAD = "Road";

    public static String EXPORT_BR_BK_HARM_TRANSPORT_MEAN_BULK_CARRIER = "BulkCarrier";

    public static String EXPORT_BR_BK_HARM_TRANSPORT_MEAN_FEEDER_VESSEL = "FeederVessel";

    public static String EXPORT_BR_BK_HARM_TRANSPORT_MEAN_RAIL_OR_ROAD = "RailOrRoad";


    public static String EXPORT_BR_BK_HARM_EQUIPMENT_CODE_ISO = "ISO";

    public static String EXPORT_BR_BK_HARM_CARGO_SCHEDB = "SchedB";

    public static String EXPORT_BR_BK_HARM_CARGO_WCO = "WCO";

    public static String EXPORT_BR_BK_HARM_EQUIPMENT_NET_WEIGHT_KGM = "KGM";
    public static String EXPORT_BR_BK_HARM_EQUIPMENT_NET_WEIGHT_LBS = "LBS";

    public static String EXPORT_BR_BK_HARM_EQUIPMENT_NET_VOLUME_CBM = "CBM";

    public static String EXPORT_BR_BK_HARM_EQUIPMENT_NET_VOLUME_CFT = "CFT";

    public static String EXPORT_BR_BK_HARM_EQUIPMENT_METER = "Meter";

    public static String EXPORT_BR_BK_HARM_EQUIPMENT_FEET = "Feet";

    public static String EXPORT_BR_BK_HARM_GREAT_DANGER = "GreatDanger";

    public static String EXPORT_BR_BK_HARM_MEDIUM_DANGER = "MediumDanger";

    public static String EXPORT_BR_BK_HARM_MINOR_DANGER = "MinorDanger";

    public static String EXPORT_BR_BK_HARM_VENT_SETTING_OPEN = "Open";

    public static String EXPORT_BR_BK_HARM_VENT_SETTING_CLOSED = "Closed";

    public static String EXPORT_BR_BK_HARM_NOT_MARINE_POLLUTANT = "NotMarinePollutant";

    public static String EXPORT_BR_BK_HARM_MARINE_POLLUTANT = "MarinePollutant";

    public static String EXPORT_BR_BK_HARM_SEVERE_MARINE_POLLUTANT = "SevereMarinePollutant";

    public static String EXPORT_BR_BK_HARM_SOLID = "Solid";

    public static String EXPORT_BR_BK_HARM_LIQUID = "Liquid";

    public static String EXPORT_BR_BK_HARM_GAS = "Gas";

    public static String EXPORT_BR_BK_HARM_MEGA_BECQUERELS = "MegaBecquerels";

    public static String EXPORT_BR_BK_HARM_PERCANTAGE_OF_ACIDVS_WATER = "PercentageOfAcidvsWater";

    public static String EXPORT_BR_BK_HARM_CBF = "CBF";

    public static String EXPORT_BR_BK_HARM_EQUIPMENT_PERCENT_HUMIDITY_PERCENT_OF_MOISTURE_IN_AIR = "PercentOfMoistureInAir";

    public static String EXPORT_BR_BK_HARM_SHIPPER_SUPPLIED = "ShipperSupplied";

    public static String EXPORT_BR_BK_HARM_CARRIER_SUPPLIED = "CarrierSupplied";

    public static String EXPORT_BR_BK_HARM_FCLFCL = "FCLFCL";

    public static String EXPORT_BR_BK_HARM_FCLLCL = "FCLLCL";

    public static String EXPORT_BR_BK_HARM_EQUIPMENT_SERVICE_TYPE_FCLFCL = "FCL/FCL";

    public static String EXPORT_BR_BK_HARM_EQUIPMENT_SERVICE_TYPE_FCLLCL = "FCL/LCL";

    public static String EXPORT_BR_BK_HARM_TEMP_CEL = "CEL";

    public static String EXPORT_BR_BK_HARM_TEMP_FAH = "FAH";

    public static String EXPORT_BR_BK_HARM_CFT = "CFT";

    public static String EXPORT_BR_BK_HARM_CBM = "CBM";

    public static String EXPORT_BR_BK_HARM_GAS_NITROGEN = "Nitrogen";

    public static String EXPORT_BR_BK_HARM_GAS_OXYGEN = "Oxygen";

    public static String EXPORT_BR_BK_HARM_GAS_CARBON_DIOXIDE = "CarbonDioxide";

    public static String EXPORT_BR_BK_HARM_GAS_PERCENT = "Percent";

    public static String EXPORT_BR_BK_HARM_REEFER_SUBCONTRACTOR = "Subcontractor";

    public static String EXPORT_BR_BK_HARM_EQUIPMENT_ABOVE_DECK = "AboveDeck";

    public static String EXPORT_BR_BK_HARM_EQUIPMENT_BELOW_DECK = "BelowDeck";

    public static String EXPORT_BR_BK_HARM_EQUIPMENT_HAULAGE_ARRANGEMENT_CARRIER_CARRIER = "CarrierCarrier";

    public static String EXPORT_BR_BK_HARM_EQUIPMENT_HAULAGE_ARRANGEMENT_CARRIER_MERCHANT = "CarrierMerchant";

    public static String EXPORT_BR_BK_HARM_EQUIPMENT_HAULAGE_ARRANGEMENT_MERCHANT_CARRIER = "MerchantCarrier";

    public static String EXPORT_BR_BK_HARM_EQUIPMENT_HAULAGE_ARRANGEMENT_MERCHANT_MERCHANT = "MerchantMerchant";

    public static String EXPORT_BR_BK_HARM_EQUIPMENT_HAULAGE_SHIP_FROM_DOOR = "ShipFromDoor";

    public static String EXPORT_BR_BK_HARM_EQUIPMENT_HAULAGE_SHIP_TO_DOOR = "ShipToDoor";

    public static String EXPORT_BR_BK_HARM_EQUIPMENT_HAULAGE_INTERMEDIATE_STOP_OFF = "IntermediateStopOff";

    public static String EXPORT_BR_BK_HARM_EQUIPMENT_HAULAGE_REQUESTED_DOOR_DELIVERY_DATE = "DeliveryDate";

    public static String EXPORT_BR_BK_HARM_EQUIPMENT_HAULAGE_EMPTY_POSITIONING_DATE = "PositioningDate";

    public static String EXPORT_BR_BK_HARM_EQUIPMENT_HAULAGE_FULL_PICK_UP_DATE_TIME = "FullPickUpDate";

    public static String EXPORT_BR_BK_HARM_EQUIPMENT_HAULAGE_REQUESTED_POSITION_DATE_AT_STOP_OFF = "PositioningDate";

    public static String EXPORT_BR_BK_HARM_EQUIPMENT_HAULAGE_REQUESTED_EMPTY_PICK_UP_DATE = "EmptyPickUpDate";

    public static String EXPORT_BR_BK_HARM_EQUIPMENT_HAULAGE_EQUIPMENT_CONTACT = "EquipmentContact";

    public static String EXPORT_BR_BK_HARM_EQUIPMENT_COMMENTS = "EquipmentComments";

    public static String EXPORT_BR_BK_HARM_EQUIPMENT_HAULAGE_EMPTY_PICK_UP = "EmptyPickUp";

    public static String EXPORT_BR_BK_HARM_REFERENCE_CUSTOMER_LOAD_REFERENCE = "CustomerLoadReference";

    public static String EXPORT_BR_BK_HARM_SO_STATUS_REQUEST = "BookingRequest";

    public static String EXPORT_BR_BK_HARM_SO_STATUS_AMEND = "BookingAmendment";

    public static String EXPORT_BR_BK_HARM_SO_STATUS_CANCEL = "BookingCancellation";

    public static String EXPORT_BR_BK_HARM_EQUIPMENT_NET_WEIGHT_LBR = "LBR";

    public static String EXPORT_BR_BK_HARM_EQUIPMENT_NET_VOLUME_MTQ = "MTQ";

    public static String EXPORT_BR_BK_HARM_EQUIPMENT_NET_VOLUME_FTQ = "FTQ";

    public static String CITY_NOT_PROVIDED = "Not Provided";

    public static String EXPORT_BR_BK_HARM_CHARGE_PARTY_ROLE_FIRST_ADDITIONAL_NOTIFY_PARTY = "FirstAdditionalNotifyParty";

    public static String EXPORT_BR_BK_HARM_CHARGE_PARTY_ROLE_SECOND_ADDITIONAL_NOTIFY_PARTY = "SecondAdditionalNotifyParty";

    public static String EXPORT_BR_BK_HARM_CHARGE_PARTY_ROLE_MESSAGE_RECEPIENT = "MessageRecipient";

    public static String EXPORT_BR_BK_HARM_CHARGE_PARTY_ROLE_SHIP_FROM = "ShipFrom";

    public static String EXPORT_BR_BK_HARM_CHARGE_PARTY_ROLE_ULTIMATE_CONSIGNEE = "UltimateConsignee";

    public static String EXPORT_BR_BK_HARM_CHARGE_PARTY_ROLE_EXPORTER = "Exporter";

    public static String EXPORT_BR_BK_HARM_CHARGE_PARTY_ROLE_SHIP_AGENT_PARTY = "ShipAgentParty";

    public static String EXPORT_BR_BK_HARM_CHARGE_PARTY_ROLE_SHIP_FROM_DOOR = "ShipFromDoor";

    public static String EXPORT_BR_BK_HARM_CHARGE_PARTY_ROLE_SHIP_TO_DOOR = "ShipToDoor";

    public static String EXPORT_BR_BK_HARM_CHARGE_PARTY_ROLE_SHIP_TO = "ShipTo";

    public static final String TARGET_FORMAT = "yyyyMMddHHmmss";

    public static final String SOURCE_FORMAT = "yyyy-MM-dd HH:mm:ss";

}

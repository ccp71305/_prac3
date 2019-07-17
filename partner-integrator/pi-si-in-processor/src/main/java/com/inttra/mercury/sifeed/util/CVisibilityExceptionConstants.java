package com.inttra.mercury.sifeed.util;

public class CVisibilityExceptionConstants {
    // Data supplimentation exception constants
    public static final String INVALID_QUALIFIER_ERROR = "Invalid Qualifer Error. ";
    public static final String UNLOC_RESOLUTION_ERROR = "UNLOC Resolution Error. ";
    public static final String EQUIPMENT_TYPE_RESOLUTION_ERROR = "Equipment Type Resolution Error. ";
    public static final String ALIAS_RESOLUTION_ERROR = "Alias Resolution Error. ";
    public static final String SCAC_ERROR = "SCAC Length Error. ";

    public static final String PARTY_WITH_ACCESS_EMPTY_CHK = "Properties/PartiesWithAccess cannot be empty, atleast one occurence is needed";
    public static final String PARTY_IDENTIFIER_VALUE_NULL_CHK = "PartiesWithAccess/PartyIdentifierValue cannot be empty, atleast one occurence is needed";

    public static final String SI_TRANSACTION_IDENT_VALUE_EMPTY_CHK = "MatchedCoreTransactions/SI Transaction identifier value cannot be empty";
    public static final String BK_TRANSACTION_IDENT_VALUE_EMPTY_CHK = "MatchedCoreTransactions/Booking Transaction identifier value cannot be empty";

    public static final String CARRIER_SCAC_LENGTH_CHK = "Carriage/CarrierSCAC should be a 4 character string";
    public static final String CARRIAGE_TRANS_STAGE_VALID_CHK = "Carriage/TransportStage can either be null or Main Carriage";
    public static final String COUNTRY_CODE_LENGTH_CHK = "Carriage/Vessel/VesselFlagCountryCode should be null or 2 character string";
    public static final String CARRIAGE_TRANS_STG_VALID_CHK = "Carriage/TransportStage is Invalid";
    public static final String CARRIAGE_NULL_CHK = "Properties/Transport/Carriage cannot be empty, atleast one occurence is needed";

    public static final String LOCATION_IDENT_VALUE_CHK = "Location/LocationIdentifierValue can be null or 5 Character String";
    public static final String LOCATION_CITY_LENGTH_CHK = "Location/City Length should not exceed 70 characters";
    public static final String LOCATION_DATES_NULL_CHK = "LocationDates/Date@Type and value cannot be empty";
    public static final String LOCATION_DATES_NOT_RESOLVED = "LocationDates cannot be resolved";

    public static final String LOCATION_DETAILS_NULL_CHK = "Locations/LocationDetails/LocationType value cannot be empty";
    public static final String LOCATION_DETAILS_MAX_OCCUR = "Locations/LocationDetails can occur maximum 5 times";
    public static final String LOCATION_TYPE_NOT_RESOLVED = "Locations/LocationDetails/Location Type not resolved";
    public static final String LOCATIONS_NULL_CHK = "Locations/LocationDetails/Location cannot be empty";
    public static final String LOCATION_TYPE_NULL_CHK = "Locations/LocationDetails/LocationType value cannot be empty";

    public static final String EVENT_LOC_IDENT_INVALID = "EventLocation/LocationIdentifierValue cannot be empty, it should be 5 character code";
    public static final String EVENT_LOC_TYPE_NULL_CHK = "EventLocation/LocationIdentifierType cannot be empty, atleast one occurence is needed";
    public static final String EVENT_DATE_INVALID = "EventDetails/EventDate/Date@value cannot be empty";
    public static final String EVENT_DATE_FORMAT_INVALID = "EventDetails/EventDate/DateFormat is invalid";
    public static final String EVENT_DATE_TYPE_INVALID = "EventDetails/EventDate/Date@Type is invalid";

    public static final String EVENT_CODE_VALUE_LENGTH_CHK = "EventDetails/EventType/EventCode@Value should not exceed more than 2 characters ";
    public static final String EVENT_LOCATION_TYPE_INVALID = "EventLocation/LocationType is invalid";
    public static final String FULL_INDICATOR_INVALID = "Full indicator value can either be True or false, but given value was: ";
    public static final String INVALID_REPORTING_ENTITY = "Details/EventDetails/ReportingEntity is mandatory";
}

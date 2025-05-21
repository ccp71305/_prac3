package com.inttra.mercury.oceanschedules.util;

import com.google.common.collect.ImmutableSet;
import com.inttra.mercury.log.MDC_TAG;

import java.time.format.DateTimeFormatter;
import java.util.Set;

public class SharedConstants {
    // Required schedule search request parameters
    public static final String ORIGIN_PORT = "originPort";
    public static final String DESTINATION_PORT = "destinationPort";
    public static final String SEARCH_DATE = "searchDate";
    public static final String SEARCH_DATE_TYPE = "searchDateType";
    public static final String WEEKS_OUT = "weeksOut";
    public static final Set<String> REQUIRED_SCHEDULE_SEARCH_REQUEST_PARAMETERS = ImmutableSet.of(ORIGIN_PORT, DESTINATION_PORT, SEARCH_DATE, SEARCH_DATE_TYPE, WEEKS_OUT);

    // Optional schedule search request parameters
    public static final String SCACS = "scacs";
    public static final String SERVICES = "services";
    public static final String VESSEL_NAME = "vesselName";
    public static final String DIRECT_ONLY = "directOnly";
    public static final String INCLUDE_NEARBY_ORIGIN_PORTS = "includeNearbyOriginPorts";
    public static final String INCLUDE_NEARBY_DESTINATION_PORTS = "includeNearbyDestinationPorts";
    public static final Set<String> OPTIONAL_SCHEDULE_SEARCH_REQUEST_PARAMETERS = ImmutableSet.of(SCACS, SERVICES, VESSEL_NAME, DIRECT_ONLY, INCLUDE_NEARBY_ORIGIN_PORTS, INCLUDE_NEARBY_DESTINATION_PORTS);

    // Enriched schedule search request parameters
    public static final String ENRICH_NEARBY_UNLOC_LIST = "nearbyPortsList";
    public static final String ENRICH_ALTERNATE_UNLOC_LIST = "alternateCodesList";
    public static final String ENRICH_ORIGIN_GEOGRAPHY = "originGeography";
    public static final String ENRICH_DESTINATION_GEOGRAPHY = "destinationGeography";
    public static final String ENRICH_ORIGIN_UNLOC_SET = "originUnlocSet";
    public static final String ENRICH_DESTINATION_UNLOC_SET = "destinationUnlocSet";
    public static final String ENRICH_CARRIER_ID = "carrierId";
    public static final String ENRICH_SCAC_CODE_SET = "scacCodeSet";

    public static final String OCEAN_VESSEL = "Ocean Vessel";
    public static final String LINER = "Liner";
    public static final String MAINLINE = "Mainline";
    public static final String EDI = "EDI";
    public static final String API = "API";

    public static final String UNSPECIFIED = "unspecified";
    public static final String DIRECT = "direct";
    public static final String TRANSSHIPMENT = "transshipment";

    public static final String INTTRA = "inttra";

    public static final String SCHEDULE_REQUEST_DATE_PATTERN = "yyyy-MM-dd";
    public static final DateTimeFormatter SCHEDULE_REQUEST_DATE_FORMATTER = DateTimeFormatter.ofPattern(SCHEDULE_REQUEST_DATE_PATTERN);

    public static final String MDC_TAG_ID = MDC_TAG.ID.getValue();

    public static final String CMA_DEF_KEY = "cma";
    public static final String HS_DEF_KEY = "hs";
    public static final String MARFRET_DEF_KEY = "mf";
    public static final String SPIL_DEF_KEY = "spil";
    public static final String WECC_DEF_KEY = "wecc";
    public static final String ELASTICSEARCH_DEF_KEY = "es_api";
    public static final String MSC_DEF_KEY = "msc";
    public static final String ONE_DEF_KEY = "one";
    public static final String MAERSK_DEF_KEY = "maersk-os";
    public static final String MAERSK_LOCATION_KEY = "maersk-location";
    public static final String OS_CLIENTS = "os-clients";
    public static final String PORT_PAIR_BUILDERS = "port-pair-builders";

    public static final String CMA_ORIGIN_KEY = "unLocodePlaceOfLoading";
    public static final String CMA_DESTINATION_KEY = "unLocodePlaceOfDischarge";
    public static final String CMA_SHIPPING_COMPANY = "shippingCompany";
    public static final String CMA_SEARCH_BY_DEPARTURE = "departureDate";
    public static final String CMA_SEARCH_BY_ARRIVAL = "arrivalDate";
    public static final String CMA_SEARCH_RANGE_IN_DAYS = "searchRange";
    public static final Integer CMA_MAX_SEARCH_DAYS = 35;
    public static final String CMA_TERMINAL_FACILITY = "Shipping Terminal";
    public static final String SWIRE_DEF_KEY = "swire";
    public static final String ZIM_DEF_KEY = "zim";
    public static final String SEALEAD_DEF_KEY = "sealead";
    public static final String HAPAGLLOYD_DEF_KEY = "hapagLloyd";
    public static final String LOCKED = "locked";
    public static final String UNLOCKED = "unlocked";
    public static final String HMM_DEF_KEY = "hmm";
    public static final String EVERGREEN_DEF_KEY = "evergreen";
    public static final String NEPTUNE_DEF_KEY = "neptune";
}

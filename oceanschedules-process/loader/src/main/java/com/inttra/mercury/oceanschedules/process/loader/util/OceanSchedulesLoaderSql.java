package com.inttra.mercury.oceanschedules.process.loader.util;

import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Provides SQL CODE and VIEW NAMES associated with OS Loader
 */
public class OceanSchedulesLoaderSql {
    public static final String CARRIER_ID_FIELD_NAME = "carrierId";
    public static final String PORT_PAIR_VIEW = "portPairs";
    public static final String ALL_SERVICE_TS_PORT_VIEW = "allServiceTsPorts";
    public static final String CARRIER_SERVICE_TS_PORT_VIEW = "carrierServiceTsPorts";
    public static final String SERVICE_LOAD_PORT_VIEW = "serviceLoadPort";
    public static final String DESTINATION_LEGS_VIEW = "destinationLegs";
    public static final String PORT_PAIRS_WITH_LEGS_VIEW = "portPairWithLegs";
    public static final String POTENTIAL_TS_VIEW = "potentialTS";
    public static final String VALID_TS_VIEW = "validTS";
    public static final String DIRECT_WITH_TS_VIEW = "directWithTs";

}

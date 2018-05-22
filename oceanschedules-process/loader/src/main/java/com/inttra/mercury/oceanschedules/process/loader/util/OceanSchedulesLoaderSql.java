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

    public static final Map<String,String> SQL_CODE = Stream.of(new String[][]{
            {CARRIER_SERVICE_TS_PORT_VIEW,
                    String.format("SELECT * FROM %s WHERE %s = %%s", ALL_SERVICE_TS_PORT_VIEW, CARRIER_ID_FIELD_NAME)},
            {SERVICE_LOAD_PORT_VIEW,
                    String.format("SELECT DISTINCT carrierId, serviceName, loadPortLocationId FROM %s", PORT_PAIR_VIEW)},
            {DESTINATION_LEGS_VIEW,
                    String.format("SELECT os.* " +
                            "FROM %s os, %s all_srv_lp" +
                            "WHERE os.CARRIER_ID = all_srv_lp.CARRIER_ID " +
                            "AND os.SERVICE_NAME = all_srv_lp.SERVICE_NAME " +
                            "AND os.DESTINATION_PORT_ID = all_srv_lp.LOAD_PORT_ID", PORT_PAIR_VIEW, SERVICE_LOAD_PORT_VIEW)},
            {PORT_PAIRS_WITH_LEGS_VIEW,
                    String.format("select lp.SCHEDULE_ID as leg1_SCHEDULE_ID, " +
                            " lp.CARRIER_ID as leg1_CARRIER_ID, " +
                            " lp.COMPANY_NAME as leg1_COMPANY_NAME, " +
                            " lp.VESSEL_NAME as leg1_VESSEL_NAME, " +
                            " lp.VOYAGE_NUMBER as leg1_VOYAGE_NUMBER, " +
                            " lp.LLOYDS_NUMBER as leg1_LLOYDS_NUMBER, " +
                            " lp.LOAD_PORT_ID as leg1_LOAD_PORT_ID, " +
                            " lp.LOAD_PORT_DESCRIPTION as leg1_LOAD_PORT_DESCRIPTION, " +
                            " lp.LOAD_PORT_UN_CODE as leg1_LOAD_PORT_UN_CODE, " +
                            " lp.LOAD_DEPARTURE_DATE as leg1_LOAD_DEPARTURE_DATE, " +
                            " lp.DESTINATION_PORT_ID as leg1_DESTINATION_PORT_ID, " +
                            " lp.DESTINATION_PORT_DESCRIPTION as leg1_DESTINATION_PORT_DESCRIPTION, " +
                            " lp.DESTINATION_PORT_UN_CODE as leg1_DESTINATION_PORT_UN_CODE, " +
                            " lp.DESTINATION_ARRIVAL_DATE as leg1_DESTINATION_ARRIVAL_DATE, " +
                            " lp.SERVICE_NAME as leg1_SERVICE_NAME, " +
                            " dp.SCHEDULE_ID as leg2_SCHEDULE_ID, " +
                            " dp.CARRIER_ID as leg2_CARRIER_ID, " +
                            " dp.COMPANY_NAME as leg2_COMPANY_NAME, " +
                            " dp.VESSEL_NAME as leg2_VESSEL_NAME, " +
                            " dp.VOYAGE_NUMBER as leg2_VOYAGE_NUMBER, " +
                            " dp.LLOYDS_NUMBER as leg2_LLOYDS_NUMBER, " +
                            " dp.LOAD_PORT_ID as leg2_LOAD_PORT_ID, " +
                            " dp.LOAD_PORT_DESCRIPTION as leg2_LOAD_PORT_DESCRIPTION, " +
                            " dp.LOAD_PORT_UN_CODE as leg2_LOAD_PORT_UN_CODE, " +
                            " dp.LOAD_DEPARTURE_DATE as leg2_LOAD_DEPARTURE_DATE, " +
                            " dp.DESTINATION_PORT_ID as leg2_DESTINATION_PORT_ID, " +
                            " dp.DESTINATION_PORT_DESCRIPTION as leg2_DESTINATION_PORT_DESCRIPTION, " +
                            " dp.DESTINATION_PORT_UN_CODE as leg2_DESTINATION_PORT_UN_CODE, " +
                            " dp.DESTINATION_ARRIVAL_DATE as leg2_DESTINATION_ARRIVAL_DATE, " +
                            " dp.SERVICE_NAME as leg2_SERVICE_NAME " +
                            "from %s lp, %s dp " +
                            "where dp.load_port_id = lp.destination_port_id " +
                            "and TO_DATE(dp.load_departure_date) >= date_add(TO_DATE(lp.destination_arrival_date)   ,1) " +
                            "and TO_DATE(dp.load_departure_date) < date_add(TO_DATE(lp.destination_arrival_date)   ,11) " +
                            "and dp.vessel_name != lp.vessel_name ", PORT_PAIR_VIEW, DESTINATION_LEGS_VIEW)},
            {POTENTIAL_TS_VIEW,
                    String.format("select all_legs.leg1_SCHEDULE_ID, " +
                            " all_legs.leg1_CARRIER_ID, " +
                            " all_legs.leg1_COMPANY_NAME, " +
                            " all_legs.leg1_VESSEL_NAME, " +
                            " all_legs.leg1_VOYAGE_NUMBER, " +
                            " all_legs.leg1_LLOYDS_NUMBER, " +
                            " all_legs.leg1_LOAD_PORT_ID, " +
                            " all_legs.leg1_LOAD_PORT_DESCRIPTION, " +
                            " all_legs.leg1_LOAD_PORT_UN_CODE, " +
                            " all_legs.leg1_LOAD_DEPARTURE_DATE, " +
                            " all_legs.leg1_DESTINATION_PORT_ID, " +
                            " all_legs.leg1_DESTINATION_PORT_DESCRIPTION, " +
                            " all_legs.leg1_DESTINATION_PORT_UN_CODE, " +
                            " all_legs.leg1_DESTINATION_ARRIVAL_DATE, " +
                            " all_legs.leg1_SERVICE_NAME, " +
                            " all_legs.leg2_SCHEDULE_ID, " +
                            " all_legs.leg2_CARRIER_ID, " +
                            " all_legs.leg2_COMPANY_NAME, " +
                            " all_legs.leg2_VESSEL_NAME, " +
                            " all_legs.leg2_VOYAGE_NUMBER, " +
                            " all_legs.leg2_LLOYDS_NUMBER, " +
                            " all_legs.leg2_LOAD_PORT_ID, " +
                            " all_legs.leg2_LOAD_PORT_DESCRIPTION, " +
                            " all_legs.leg2_LOAD_PORT_UN_CODE, " +
                            " all_legs.leg2_LOAD_DEPARTURE_DATE, " +
                            " all_legs.leg2_DESTINATION_PORT_ID, " +
                            " all_legs.leg2_DESTINATION_PORT_DESCRIPTION, " +
                            " all_legs.leg2_DESTINATION_PORT_UN_CODE, " +
                            " all_legs.leg2_DESTINATION_ARRIVAL_DATE, " +
                            " all_legs.leg2_SERVICE_NAME " +
                            "from %s all_legs " +
                            "where not exists ( " +
                            "	select 1 " +
                            "	from %s cs " +
                            "	where cs.SERVICE_NAME = all_legs.leg1_SERVICE_NAME " +
                            "	and cs.LOAD_PORT_ID = all_legs.leg2_DESTINATION_PORT_ID " +
                            ")", PORT_PAIRS_WITH_LEGS_VIEW, SERVICE_LOAD_PORT_VIEW)},
            {VALID_TS_VIEW,
                    String.format("SELECT ts_legs.leg1_SCHEDULE_ID, " +
                            " ts_legs.leg1_CARRIER_ID, " +
                            " ts_legs.leg1_COMPANY_NAME, " +
                            " ts_legs.leg1_VESSEL_NAME, " +
                            " ts_legs.leg1_VOYAGE_NUMBER, " +
                            " ts_legs.leg1_LLOYDS_NUMBER, " +
                            " ts_legs.leg1_LOAD_PORT_ID, " +
                            " ts_legs.leg1_LOAD_PORT_DESCRIPTION, " +
                            " ts_legs.leg1_LOAD_PORT_UN_CODE, " +
                            " ts_legs.leg1_LOAD_DEPARTURE_DATE, " +
                            " ts_legs.leg1_DESTINATION_PORT_ID, " +
                            " ts_legs.leg1_DESTINATION_PORT_DESCRIPTION, " +
                            " ts_legs.leg1_DESTINATION_PORT_UN_CODE, " +
                            " ts_legs.leg1_DESTINATION_ARRIVAL_DATE, " +
                            " ts_legs.leg1_SERVICE_NAME, " +
                            " ts_legs.leg2_SCHEDULE_ID, " +
                            " ts_legs.leg2_CARRIER_ID, " +
                            " ts_legs.leg2_COMPANY_NAME, " +
                            " ts_legs.leg2_VESSEL_NAME, " +
                            " ts_legs.leg2_VOYAGE_NUMBER, " +
                            " ts_legs.leg2_LLOYDS_NUMBER, " +
                            " ts_legs.leg2_LOAD_PORT_ID, " +
                            " ts_legs.leg2_LOAD_PORT_DESCRIPTION, " +
                            " ts_legs.leg2_LOAD_PORT_UN_CODE, " +
                            " ts_legs.leg2_LOAD_DEPARTURE_DATE, " +
                            " ts_legs.leg2_DESTINATION_PORT_ID, " +
                            " ts_legs.leg2_DESTINATION_PORT_DESCRIPTION, " +
                            " ts_legs.leg2_DESTINATION_PORT_UN_CODE, " +
                            " ts_legs.leg2_DESTINATION_ARRIVAL_DATE, " +
                            " ts_legs.leg2_SERVICE_NAME " +
                            " FROM %s ts_legs " +
                            " WHERE EXISTS ( " +
                            "   SELECT 1 " +
                            "   FROM %s f " +
                            "   WHERE f.leg1ServiceName = ts_legs.leg1_SERVICE_NAME " +
                            "   AND f.leg2ServiceName = ts_legs.leg2_SERVICE_NAME " +
                            "   AND f.transshipmentPortUncode = ts_legs.leg2_LOAD_PORT_UN_CODE " +
                            ")", POTENTIAL_TS_VIEW, CARRIER_SERVICE_TS_PORT_VIEW)},
            {DIRECT_WITH_TS_VIEW,
                    String.format("SELECT os.SCHEDULE_ID as direct_SCHEDULE_ID, " +
                                    " os.CARRIER_ID as direct_CARRIER_ID, " +
                                    " os.COMPANY_NAME as direct_COMPANY_NAME, " +
                                    " os.VESSEL_NAME as direct_VESSEL_NAME, " +
                                    " os.VOYAGE_NUMBER as direct_VOYAGE_NUMBER, " +
                                    " os.LLOYDS_NUMBER as direct_LLOYDS_NUMBER, " +
                                    " os.LOAD_PORT_ID as direct_LOAD_PORT_ID, " +
                                    " os.LOAD_PORT_DESCRIPTION as direct_LOAD_PORT_DESCRIPTION, " +
                                    " os.LOAD_PORT_UN_CODE as direct_LOAD_PORT_UN_CODE, " +
                                    " os.LOAD_DEPARTURE_DATE as direct_LOAD_DEPARTURE_DATE, " +
                                    " os.DESTINATION_PORT_ID as direct_DESTINATION_PORT_ID, " +
                                    " os.DESTINATION_PORT_DESCRIPTION as direct_DESTINATION_PORT_DESCRIPTION, " +
                                    " os.DESTINATION_PORT_UN_CODE as direct_DESTINATION_PORT_UN_CODE, " +
                                    " os.DESTINATION_ARRIVAL_DATE as direct_DESTINATION_ARRIVAL_DATE, " +
                                    " os.SERVICE_NAME as direct_SERVICE_NAME, " +
                                    " ts.leg1_SCHEDULE_ID, " +
                                    " ts.leg1_CARRIER_ID, " +
                                    " ts.leg1_COMPANY_NAME, " +
                                    " ts.leg1_VESSEL_NAME, " +
                                    " ts.leg1_VOYAGE_NUMBER, " +
                                    " ts.leg1_LLOYDS_NUMBER, " +
                                    " ts.leg1_LOAD_PORT_ID, " +
                                    " ts.leg1_LOAD_PORT_DESCRIPTION, " +
                                    " ts.leg1_LOAD_PORT_UN_CODE, " +
                                    " ts.leg1_LOAD_DEPARTURE_DATE, " +
                                    " ts.leg1_DESTINATION_PORT_ID, " +
                                    " ts.leg1_DESTINATION_PORT_DESCRIPTION, " +
                                    " ts.leg1_DESTINATION_PORT_UN_CODE, " +
                                    " ts.leg1_DESTINATION_ARRIVAL_DATE, " +
                                    " ts.leg1_SERVICE_NAME, " +
                                    " ts.leg2_SCHEDULE_ID, " +
                                    " ts.leg2_CARRIER_ID, " +
                                    " ts.leg2_COMPANY_NAME, " +
                                    " ts.leg2_VESSEL_NAME, " +
                                    " ts.leg2_VOYAGE_NUMBER, " +
                                    " ts.leg2_LLOYDS_NUMBER, " +
                                    " ts.leg2_LOAD_PORT_ID, " +
                                    " ts.leg2_LOAD_PORT_DESCRIPTION, " +
                                    " ts.leg2_LOAD_PORT_UN_CODE, " +
                                    " ts.leg2_LOAD_DEPARTURE_DATE, " +
                                    " ts.leg2_DESTINATION_PORT_ID, " +
                                    " ts.leg2_DESTINATION_PORT_DESCRIPTION, " +
                                    " ts.leg2_DESTINATION_PORT_UN_CODE, " +
                                    " ts.leg2_DESTINATION_ARRIVAL_DATE, " +
                                    " ts.leg2_SERVICE_NAME " +
                                    " FROM %s os " +
                                    " LEFT OUTER JOIN %s ts " +
                                    " ON ts.leg1_LOAD_PORT_ID = os.LOAD_PORT_ID " +
                                    " AND ts.leg1_LOAD_DEPARTURE_DATE = os.LOAD_DEPARTURE_DATE  " +
                                    " AND ts.leg1_VESSEL_NAME = os.VESSEL_NAME " +
                                    " AND ts.leg1_SERVICE_NAME = os.SERVICE_NAME " +
                                    " AND ts.leg2_DESTINATION_PORT_ID = os.DESTINATION_PORT_ID " +
                                    " AND ts.leg2_DESTINATION_ARRIVAL_DATE = os.DESTINATION_ARRIVAL_DATE "
                            , PORT_PAIR_VIEW, VALID_TS_VIEW)}
    }).collect(Collectors.toMap(s -> s[0], s -> s[1]));
}

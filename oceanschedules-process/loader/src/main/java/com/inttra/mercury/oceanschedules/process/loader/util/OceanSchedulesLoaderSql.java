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
                            " FROM %s os, %s all_srv_lp " +
                            " WHERE os.carrierId = all_srv_lp.carrierId " +
                            " AND os.serviceName = all_srv_lp.serviceName " +
                            " AND os.destinationPortLocationId = all_srv_lp.loadPortLocationId", PORT_PAIR_VIEW, SERVICE_LOAD_PORT_VIEW)},
            {PORT_PAIRS_WITH_LEGS_VIEW,
                    String.format("select lp.shortenedScheduleId as leg1_SCHEDULE_ID, " +
                            " lp.carrierId as leg1_CARRIER_ID, " +
                            " lp.companyName as leg1_COMPANY_NAME, " +
                            " lp.vesselName as leg1_VESSEL_NAME, " +
                            " lp.voyageNumber as leg1_VOYAGE_NUMBER, " +
                            " lp.lloydsNumber as leg1_LLOYDS_NUMBER, " +
                            " lp.loadPortLocationId as leg1_LOAD_PORT_ID, " +
                            " lp.loadPortName as leg1_LOAD_PORT_DESCRIPTION, " +
                            " lp.loadPortUnLocCode as leg1_LOAD_PORT_UN_CODE, " +
                            " lp.loadPortDepartureDate as leg1_LOAD_DEPARTURE_DATE, " +
                            " lp.destinationPortLocationId as leg1_DESTINATION_PORT_ID, " +
                            " lp.destinationPortName as leg1_DESTINATION_PORT_DESCRIPTION, " +
                            " lp.destinationPortUnLocCode as leg1_DESTINATION_PORT_UN_CODE, " +
                            " lp.destinationPortArrivalDate as leg1_DESTINATION_ARRIVAL_DATE, " +
                            " lp.serviceName as leg1_SERVICE_NAME, " +
                            " dp.shortenedScheduleId as leg2_SCHEDULE_ID, " +
                            " dp.carrierId as leg2_CARRIER_ID, " +
                            " dp.companyName as leg2_COMPANY_NAME, " +
                            " dp.vesselName as leg2_VESSEL_NAME, " +
                            " dp.voyageNumber as leg2_VOYAGE_NUMBER, " +
                            " dp.lloydsNumber as leg2_LLOYDS_NUMBER, " +
                            " dp.loadPortLocationId as leg2_LOAD_PORT_ID, " +
                            " dp.loadPortName as leg2_LOAD_PORT_DESCRIPTION, " +
                            " dp.loadPortUnLocCode as leg2_LOAD_PORT_UN_CODE, " +
                            " dp.loadPortDepartureDate as leg2_LOAD_DEPARTURE_DATE, " +
                            " dp.destinationPortLocationId as leg2_DESTINATION_PORT_ID, " +
                            " dp.destinationPortName as leg2_DESTINATION_PORT_DESCRIPTION, " +
                            " dp.destinationPortUnLocCode as leg2_DESTINATION_PORT_UN_CODE, " +
                            " dp.destinationPortArrivalDate as leg2_DESTINATION_ARRIVAL_DATE, " +
                            " dp.serviceName as leg2_SERVICE_NAME " +
                            " from %s lp, %s dp " +
                            " where dp.loadPortLocationId = lp.destinationPortLocationId " +
                            " and TO_DATE(dp.loadPortDepartureDate) >= date_add(TO_DATE(lp.destinationPortArrivalDate)   ,1) " +
                            " and TO_DATE(dp.loadPortDepartureDate) < date_add(TO_DATE(lp.destinationPortArrivalDate)   ,11) " +
                            " and dp.vesselName != lp.vesselName ", PORT_PAIR_VIEW, DESTINATION_LEGS_VIEW)},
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
                            " from %s all_legs " +
                            " where not exists ( " +
                            "	select 1 " +
                            "	from %s cs " +
                            "	where cs.serviceName = all_legs.leg1_SERVICE_NAME " +
                            "	and cs.loadPortLocationId = all_legs.leg2_DESTINATION_PORT_ID " +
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
                    String.format("SELECT os.shortenedScheduleId as direct_SCHEDULE_ID, " +
                                    " os.carrierId as direct_CARRIER_ID, " +
                                    " os.companyName as direct_COMPANY_NAME, " +
                                    " os.vesselName as direct_VESSEL_NAME, " +
                                    " os.voyageNumber as direct_VOYAGE_NUMBER, " +
                                    " os.lloydsNumber as direct_LLOYDS_NUMBER, " +
                                    " os.loadPortLocationId as direct_LOAD_PORT_ID, " +
                                    " os.loadPortName as direct_LOAD_PORT_DESCRIPTION, " +
                                    " os.loadPortUnLocCode as direct_LOAD_PORT_UN_CODE, " +
                                    " os.loadPortDepartureDate as direct_LOAD_DEPARTURE_DATE, " +
                                    " os.destinationPortLocationId as direct_DESTINATION_PORT_ID, " +
                                    " os.destinationPortName as direct_DESTINATION_PORT_DESCRIPTION, " +
                                    " os.destinationPortUnLocCode as direct_DESTINATION_PORT_UN_CODE, " +
                                    " os.destinationPortArrivalDate as direct_DESTINATION_ARRIVAL_DATE, " +
                                    " os.serviceName as direct_SERVICE_NAME, " +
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
                                    " ON ts.leg1_LOAD_PORT_ID = os.loadPortLocationId " +
                                    " AND ts.leg1_LOAD_DEPARTURE_DATE = os.loadPortDepartureDate  " +
                                    " AND ts.leg1_VESSEL_NAME = os.vesselName " +
                                    " AND ts.leg1_SERVICE_NAME = os.serviceName " +
                                    " AND ts.leg2_DESTINATION_PORT_ID = os.destinationPortLocationId " +
                                    " AND ts.leg2_DESTINATION_ARRIVAL_DATE = os.destinationPortArrivalDate "
                            , PORT_PAIR_VIEW, VALID_TS_VIEW)}
    }).collect(Collectors.toMap(s -> s[0], s -> s[1]));
}

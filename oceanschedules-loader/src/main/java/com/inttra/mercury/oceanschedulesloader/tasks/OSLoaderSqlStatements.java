package com.inttra.mercury.oceanschedulesloader.tasks;

public enum OSLoaderSqlStatements {
    GET_ALL_LEGS(
            "select lp.SCHEDULE_ID as leg1_SCHEDULE_ID, " +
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
                    "from lp, dp " +
                    "where dp.load_port_id = lp.destination_port_id " +
                    "and TO_DATE(CAST(UNIX_TIMESTAMP(dp.load_departure_date) AS TIMESTAMP)) >= date_add(TO_DATE(CAST(UNIX_TIMESTAMP(lp.destination_arrival_date) AS TIMESTAMP))   ,1) " +
                    "and TO_DATE(CAST(UNIX_TIMESTAMP(dp.load_departure_date) AS TIMESTAMP)) < date_add(TO_DATE(CAST(UNIX_TIMESTAMP(lp.destination_arrival_date) AS TIMESTAMP))   ,31) " +
                    "and dp.vessel_name != lp.vessel_name "
    ),

    GET_TS_LEGS(
            "select all_legs.leg1_SCHEDULE_ID, " +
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
                    "from all_legs " +
                    "where not exists ( " +
                    "	select 1 " +
                    "	from srv_lp cs " +
                    "	where cs.SERVICE_NAME = all_legs.leg1_SERVICE_NAME " +
                    "	and cs.LOAD_PORT_ID = all_legs.leg2_DESTINATION_PORT_ID " +
                    ")"
    ),
    
    APPLY_SERVICE_FILTER_TS_LEGS(
            "select ts_legs.leg1_SCHEDULE_ID, " +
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
                    " ts_legs.leg2_SERVICE_NAME, " +
                    " case when isnull(f.transshipmentPortUncode) then 1 " +
                    "      when f.transshipmentPortUncode = ts_legs.leg2_LOAD_PORT_UN_CODE then 1 " +
                    "      else 0 end as include_ts " +
                    "from ts_legs " +
                    "left join services_ts_filter f " +
                    "on f.leg1ServiceName = ts_legs.leg1_SERVICE_NAME " +
                    "and f.leg2ServiceName = ts_legs.leg2_SERVICE_NAME "
    ),

    GET_DIRECT_AND_TS(
            "select os.SCHEDULE_ID as direct_SCHEDULE_ID, " +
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
                    "from lp os " +
                    "left outer join filtered_ts_legs ts " +
                    "on ts.leg1_LOAD_PORT_ID = os.LOAD_PORT_ID " +
                    "and ts.leg1_LOAD_DEPARTURE_DATE = os.LOAD_DEPARTURE_DATE  " +
                    "and ts.leg1_VESSEL_NAME = os.VESSEL_NAME " +
                    "and ts.leg1_SERVICE_NAME = os.SERVICE_NAME " +
                    "and ts.leg2_DESTINATION_PORT_ID = os.DESTINATION_PORT_ID " +
                    "and ts.leg2_DESTINATION_ARRIVAL_DATE = os.DESTINATION_ARRIVAL_DATE " +
                    "and ts.include_ts = 1"
    ),
    UNIQUE_CARRIER_SERVICE_LOAD_PORT(
            "SELECT DISTINCT CARRIER_ID, SERVICE_NAME, LOAD_PORT_ID from os"
    ),
    UNIQUE_CARRIER(
            "SELECT DISTINCT carrier_id FROM all_srv_lp"
    ),
    GET_DESTINATION_LEGS(
            "SELECT os.* " +
                    "from os, all_srv_lp " +
                    "where os.CARRIER_ID = all_srv_lp.CARRIER_ID " +
                    "and os.SERVICE_NAME = all_srv_lp.SERVICE_NAME " +
                    "and os.DESTINATION_PORT_ID = all_srv_lp.LOAD_PORT_ID"
    );
    private final String sql;

    OSLoaderSqlStatements(String sql) {
        this.sql = sql;
    }

    public String getSql() {
        return sql;
    }
}

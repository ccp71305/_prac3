package com.inttra.mercury.oceanschedulesloader.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Record structure used for Elasticsearch
 * NOTE: The source file (OS Carrier Data) has more fields
 * than what are used below. The complete record structure of the source file
 * is listed below (with indexes):
 *  0 SCHEDULE_ID
 *  1 CARRIER_ID
 *  2 CONVEYANCE_REFERENCE_NUMBER  -- IGNORED
 *  3 COMPANY_NAME
 *  4 VESSEL_NAME
 *  5 VOYAGE_NUMBER
 *  6 LLOYDS_NUMBER
 *  7 LOAD_PORT_ID
 *  8 LOAD_PORT_DESCRIPTION
 *  9 LOAD_PORT_UN_CODE
 * 10 LOAD_ACTION_ID               -- IGNORED
 * 11 LOAD_ARRIVAL_DATE            -- IGNORED
 * 12 LOAD_ARRIVAL_ACTUAL          -- IGNORED
 * 13 LOAD_DEPARTURE_DATE
 * 14 LOAD_DEPARTURE_ACTUAL        -- IGNORED
 * 15 DESTINATION_PORT_ID
 * 16 DESTINATION_PORT_DESCRIPTION
 * 17 DESTINATION_PORT_UN_CODE
 * 18 DESTINATION_ACTION_ID        -- IGNORED
 * 19 DESTINATION_ARRIVAL_DATE
 * 20 DESTINATION_ARRIVAL_ACTUAL   -- IGNORED
 * 21 DESTINATION_DEPARTURE_DATE   -- IGNORED
 * 22 DESTINATION_DEPARTURE_ACTUAL -- IGNORED
 * 23 LAST_UPDATED                 -- IGNORED
 * 24 DQ_INDEX                     -- IGNORED
 * 25 SERVICE_NAME
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OSRecord {
    public final static int SCHEDULE_ID_IDX = 0;
    public final static int CARRIER_ID_IDX = 1;
    public final static int COMPANY_NAME_IDX = 3;
    public final static int VESSEL_NAME_IDX = 4;
    public final static int VOYAGE_NUMBER_IDX = 5;
    public final static int LLOYDS_NUMBER_IDX = 6;
    public final static int LOAD_PORT_ID_IDX = 7;
    public final static int LOAD_PORT_DESCRIPTION_IDX = 8;
    public final static int LOAD_PORT_UN_CODE_IDX = 9;
    public final static int LOAD_DEPARTURE_DATE_IDX = 13;
    public final static int DESTINATION_PORT_ID_IDX = 15;
    public final static int DESTINATION_PORT_DESCRIPTION_IDX = 16;
    public final static int DESTINATION_PORT_UN_CODE_IDX = 17;
    public final static int DESTINATION_ARRIVAL_DATE_IDX = 19;
    public final static int SERVICE_NAME_IDX = 25;
    private String SCHEDULE_ID;
    private String CARRIER_ID;
    private String COMPANY_NAME;
    private String VESSEL_NAME;
    private String VOYAGE_NUMBER;
    private String LLOYDS_NUMBER;
    private String LOAD_PORT_ID;
    private String LOAD_PORT_DESCRIPTION;
    private String LOAD_PORT_UN_CODE;
    private String LOAD_DEPARTURE_DATE;
    private String DESTINATION_PORT_ID;
    private String DESTINATION_PORT_DESCRIPTION;
    private String DESTINATION_PORT_UN_CODE;
    private String DESTINATION_ARRIVAL_DATE;
    private String SERVICE_NAME;
}

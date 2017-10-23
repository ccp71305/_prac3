package com.inttra.mercury.oceanschedulesloader.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OSRecordWithLegs implements Serializable {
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
    private List<Map<String,Object>> LEGS;
}

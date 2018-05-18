package com.inttra.mercury.oceanschedules.process.loader.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
//TODO: Test theory: Use json properties to rename field (replace _ with camelCase)
//TODO: Also adjust spark config not to auto create es index
public class ElasticSearchOSRecord implements Serializable {
    private String schedule_id;
    private String carrier_id;
    private String company_name;
    private String vessel_name;
    private String voyage_number;
    private String lloyds_number;
    private String load_port_id;
    private String load_port_description;
    private String load_port_un_code;
    private String load_departure_date;
    private String destination_port_id;
    private String destination_port_description;
    private String destination_port_un_code;
    private String destination_arrival_date;
    private String service_name;
    private List<Map<String,Object>> legs;
}


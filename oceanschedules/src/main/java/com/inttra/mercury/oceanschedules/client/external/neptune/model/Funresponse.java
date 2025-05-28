package com.inttra.mercury.oceanschedules.client.external.neptune.model;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
@NoArgsConstructor
public class Funresponse {
    private String sourceCountry;
    @JsonProperty("leg_type")
    private String legType;
    @JsonProperty("noOfTransshipMent")
    private int noOfTransShipment;
    @JsonProperty("vessel_code")
    private String vesselCode;
    @JsonProperty("delivery_name")
    private String deliveryName;
    private String sourcePortName;
    private String origin;
    @JsonProperty("disch_callid")
    private String dischCallid;
    private boolean feederInvolved;
    @JsonProperty("load_callid")
    private String loadCallid;
    private String eta;
    private String etd;
    private String destinationPortName;
    @JsonProperty("service_code")
    private String serviceCode;
    @JsonProperty("origin_name")
    private String originName;
    @JsonProperty("vessel_operator")
    private String vesselOperator;
    private String delivery;
    @JsonProperty("service_name")
    private String serviceName;
    @JsonProperty("vessel_imo")
    private String vesselImo;
    private String bound;
    @JsonProperty("voyage_number")
    private String voyageNumber;
    @JsonProperty("vessel_owner_type")
    private String vesselOwnerType;
    @JsonProperty("vessel_name")
    private String vesselName;
    @JsonProperty("default_route")
    private String defaultRoute;
    private String destinationCountry;
    @JsonProperty("default_route_order")
    private int defaultRouteOrder;
    @JsonProperty("inland_flag")
    private String inlandFlag;
    @JsonProperty("transit_time")
    private int transitTime;
    private String secondary1;
    @JsonProperty("vessel_operator_name")
    private String vesselOperatorName;
    private String secondary2;
    @JsonProperty("transshipment_count")
    private int transshipmentCount;
    @JsonProperty("portpair")
    private ArrayList<NeptunePortPair> neptunePortPairs;

}
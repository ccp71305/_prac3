package com.inttra.mercury.oceanschedules.client.external.elasticsearch.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.google.gson.annotations.SerializedName;
import lombok.Data;

/**
 * Elastic Search representation of a Schedule Leg (intermediate Port-Pairs traveled between First Origin and Final Destination)
 * Uses Jackson and GSON annotations for serialization/deserialization
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ElasticSearchLeg {
    @JsonProperty("sequence")
    @SerializedName("sequence")
    private long sequence;

    @JsonProperty("carrier_id")
    @SerializedName("carrier_id")
    private String carrierId;

    @JsonProperty("destination_arrival_date")
    @SerializedName("destination_arrival_date")
    private String destinationArrivalDate;

    @JsonProperty("destination_port_un_code")
    @SerializedName("destination_port_un_code")
    private String destinationUncode;

    @JsonProperty("lloyds_number")
    @SerializedName("lloyds_number")
    private String lloydsNumber;

    @JsonProperty("load_departure_date")
    @SerializedName("load_departure_date")
    private String loadDepartureDate;

    @JsonProperty("load_port_un_code")
    @SerializedName("load_port_un_code")
    private String loadUncode;

    @JsonProperty("schedule_id")
    @SerializedName("schedule_id")
    private String scheduleId;

    @JsonProperty("service_name")
    @SerializedName("service_name")
    private String serviceName;

    @JsonProperty("vessel_name")
    @SerializedName("vessel_name")
    private String vesselName;

    @JsonProperty("voyage_number")
    @SerializedName("voyage_number")
    private String voyageNumber;
}


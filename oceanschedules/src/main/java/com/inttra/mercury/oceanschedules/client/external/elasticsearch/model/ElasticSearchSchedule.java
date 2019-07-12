package com.inttra.mercury.oceanschedules.client.external.elasticsearch.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.google.gson.annotations.SerializedName;
import lombok.Data;

import java.util.List;

/**
 * Elastic Search representation of a Schedule (Port-Pair)
 * Uses Jackson and GSON annotations for serialization/deserialization
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ElasticSearchSchedule {
    @JsonProperty("CARRIER_ID")
    @SerializedName("CARRIER_ID")
    private String carrierId;

    @JsonProperty("DESTINATION_ARRIVAL_ACTUAL")
    @SerializedName("DESTINATION_ARRIVAL_ACTUAL")
    private boolean destinationArrivalDateActualFlag;

    @JsonProperty("DESTINATION_ARRIVAL_DATE")
    @SerializedName("DESTINATION_ARRIVAL_DATE")
    private String destinationArrivalDate;

    @JsonProperty("DESTINATION_PORT_UN_CODE")
    @SerializedName("DESTINATION_PORT_UN_CODE")
    private String destinationUncode;

    @JsonProperty("LEGS")
    @SerializedName("LEGS")
    private List<ElasticSearchLeg> legs;

    @JsonProperty("LLOYDS_NUMBER")
    @SerializedName("LLOYDS_NUMBER")
    private String lloydsNumber;

    @JsonProperty("LOAD_DEPARTURE_ACTUAL")
    @SerializedName("LOAD_DEPARTURE_ACTUAL")
    private boolean loadDepartureDateActualFlag;

    @JsonProperty("LOAD_DEPARTURE_DATE")
    @SerializedName("LOAD_DEPARTURE_DATE")
    private String loadDepartureDate;

    @JsonProperty("LOAD_PORT_UN_CODE")
    @SerializedName("LOAD_PORT_UN_CODE")
    private String loadUncode;

    @JsonProperty("SCHEDULE_ID")
    @SerializedName("SCHEDULE_ID")
    private String scheduleId;

    @JsonProperty("SERVICE_NAME")
    @SerializedName("SERVICE_NAME")
    private String serviceName;

    @JsonProperty("VESSEL_NAME")
    @SerializedName("VESSEL_NAME")
    private String vesselName;

    @JsonProperty("VOYAGE_NUMBER")
    @SerializedName("VOYAGE_NUMBER")
    private String voyageNumber;
}

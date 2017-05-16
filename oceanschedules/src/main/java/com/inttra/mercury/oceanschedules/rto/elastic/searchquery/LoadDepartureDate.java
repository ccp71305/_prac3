package com.inttra.mercury.oceanschedules.rto.elastic.searchquery;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * json contract 'LoadDepartureDate' object of LoadDepartureDateRange filter for
 * the internal schedule data query
 *
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class LoadDepartureDate {

    @JsonProperty("gte")
    private String gte;
    @JsonProperty("format")
    private String format;
}

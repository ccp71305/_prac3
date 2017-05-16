package com.inttra.mercury.oceanschedules.rto.elastic.searchquery;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * json contract 'load departure date' term object for the internal schedule
 * data query
 *
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class LoadDepartureDateRange implements RangeFilter {

    @JsonProperty("LOAD_DEPARTURE_DATE")
    private LoadDepartureDate loadDepartureDate;
}

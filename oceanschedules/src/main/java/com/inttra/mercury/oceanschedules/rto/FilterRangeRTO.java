package com.inttra.mercury.oceanschedules.rto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;


/**
 * json contract 'filter range' object for the internal schedule data query
 *
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class FilterRangeRTO {

    @JsonProperty("LOAD_DEPARTURE_DATE")
    public LoadDepartureDateRTO loadDepartureDate;
}

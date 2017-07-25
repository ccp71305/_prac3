package com.inttra.mercury.oceanschedules.rto.elastic.searchquery;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * json contract 'destination arrival date' range object for the internal schedule
 * data query
 *
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class DestinationArrivalDateRange implements RangeFilter {

    @JsonProperty("DESTINATION_ARRIVAL_DATE")
    private DateRange dateRange;
}

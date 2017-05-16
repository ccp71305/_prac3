package com.inttra.mercury.oceanschedules.rto.elastic.searchquery;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * json contract 'RangeFilterType' object for applying RangeFilter's the
 * internal schedule data query
 *
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class RangeFilterType implements ScheduleFilter {

    @JsonProperty("range")
    private RangeFilter range;
}

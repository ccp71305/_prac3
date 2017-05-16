package com.inttra.mercury.oceanschedules.rto.elastic.searchquery;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import lombok.Data;

/**
 * * json contract 'bool' object for the internal schedule data query
 *
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Bool {
    
    @JsonProperty("must")
    private Must must;
    @JsonProperty("filter")
    private List<ScheduleFilter> filter;
}

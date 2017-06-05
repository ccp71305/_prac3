package com.inttra.mercury.oceanschedules.rto.elastic.searchquery;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * json contract 'DateRange' object containing date range attributes for
 * the internal schedule data query
 *
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class DateRange {

    @JsonProperty("gte")
    private String gte;
    @JsonProperty("lte")
    private String lte;
    @JsonProperty("format")
    private String format;
}

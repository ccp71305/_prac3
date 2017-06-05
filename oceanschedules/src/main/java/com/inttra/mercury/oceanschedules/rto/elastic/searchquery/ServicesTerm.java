package com.inttra.mercury.oceanschedules.rto.elastic.searchquery;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import lombok.Data;

/**
 * json contract 'SERVICE_NAME' TermFilter for the internal schedule
 * data query
 *
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ServicesTerm implements TermFilter {

    @JsonProperty("SERVICE_NAME")
    private List<String> services;
}

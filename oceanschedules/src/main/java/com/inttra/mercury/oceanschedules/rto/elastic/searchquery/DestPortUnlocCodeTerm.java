package com.inttra.mercury.oceanschedules.rto.elastic.searchquery;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * json contract 'DESTINATION_PORT_UN_CODE' TermFilter for the internal schedule
 * data query
 *
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class DestPortUnlocCodeTerm implements TermFilter {

    @JsonProperty("DESTINATION_PORT_UN_CODE")
    private String[] destinationPortUnlocCodes;
}

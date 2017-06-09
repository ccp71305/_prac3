package com.inttra.mercury.oceanschedules.rto.elastic.searchquery;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * json contract 'LoadPortUnlocCodeTerm' TermFilter object for the internal
 * schedule data query
 *
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class LoadPortUnlocCodeTerm implements TermFilter {

    @JsonProperty("LOAD_PORT_UN_CODE")
    private String[] loadPortUnlocCodes;
}

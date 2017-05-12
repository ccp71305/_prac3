package com.inttra.mercury.oceanschedules.rto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;


/**
 * json contract 'filter term' object for the internal schedule data query
 *
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class FilterTermRTO {
    
    @JsonProperty("LOAD_PORT_UN_CODE")
    public String loadPortUnlocCode;
    
    @JsonProperty("DESTINATION_PORT_UN_CODE")
    public String destinationPortUnlocCode;
}

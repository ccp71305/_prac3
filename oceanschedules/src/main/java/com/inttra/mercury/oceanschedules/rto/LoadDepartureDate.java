package com.inttra.mercury.oceanschedules.rto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;


/**
 *
 *
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class LoadDepartureDate {
    
    @JsonProperty("gte")
    private String gte;
    @JsonProperty("format")
    private String format;
}

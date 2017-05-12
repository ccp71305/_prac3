package com.inttra.mercury.oceanschedules.rto;

import com.fasterxml.jackson.annotation.JsonInclude;


/**
 * json contract 'load departure date' term object for the internal schedule data query
 *
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class LoadDepartureDateRTO {

    public String gte;
    public String format;
}

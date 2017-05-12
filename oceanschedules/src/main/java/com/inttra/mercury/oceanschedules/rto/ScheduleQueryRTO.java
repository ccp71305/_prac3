package com.inttra.mercury.oceanschedules.rto;

import com.fasterxml.jackson.annotation.JsonInclude;


/**
 * json contract 'query' object for the internal schedule data query
 *
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ScheduleQueryRTO {

    public BoolRTO bool;
}

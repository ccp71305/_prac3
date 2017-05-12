package com.inttra.mercury.oceanschedules.rto;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * json contract 'filter' object for the internal schedule data query
 *
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class FilterRTO {

    public FilterRangeRTO range;
    public FilterTermRTO term;
}

package com.inttra.mercury.oceanschedules.rto;

import com.fasterxml.jackson.annotation.JsonInclude;


/**
 * json contract 'must' object for the internal schedule data query
 *
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class MustRTO {
    
    public MustTermsRTO terms;
}

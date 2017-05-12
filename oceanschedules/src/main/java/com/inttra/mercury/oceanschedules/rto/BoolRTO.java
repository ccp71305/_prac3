package com.inttra.mercury.oceanschedules.rto;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.List;

/**
 * * json contract 'bool' object for the internal schedule data query
 *
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class BoolRTO {
    
    public MustRTO must;
    public List<FilterRTO> filter;
}

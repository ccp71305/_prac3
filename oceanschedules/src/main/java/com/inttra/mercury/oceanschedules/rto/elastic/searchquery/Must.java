package com.inttra.mercury.oceanschedules.rto.elastic.searchquery;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;


/**
 * json contract 'must' object for the internal schedule data query
 *
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Must {
    
    private MustTerms terms;
}

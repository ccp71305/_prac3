package com.inttra.mercury.oceanschedules.rto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/**
 * json contract 'must terms' object for the internal schedule data query
 *
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class MustTermsRTO {
    
    @JsonProperty("COMPANY_NAME")
    public List<String> companyName;
}

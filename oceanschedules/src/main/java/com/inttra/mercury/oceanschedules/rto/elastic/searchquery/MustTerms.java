package com.inttra.mercury.oceanschedules.rto.elastic.searchquery;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.Set;
import lombok.Data;

/**
 * json contract 'must terms' object for the internal schedule data query
 *
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class MustTerms {
    
    @JsonProperty("CARRIER_ID")
    private Set<String> carrierIds;
    
    @JsonProperty("COMPANY_NAME")
    private Set<String> companyName;
}

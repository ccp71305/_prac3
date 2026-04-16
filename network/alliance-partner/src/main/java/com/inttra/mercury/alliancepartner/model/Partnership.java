package com.inttra.mercury.alliancepartner.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class Partnership {

    String partnerName;
    String partnerCompanyId;
    String partnerType;
    String displayName;
    
}

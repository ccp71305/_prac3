package com.inttra.mercury.oceanschedules.client.external.hapagLloyd.auth.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class HapagLloydAuthRequest {
    private String userId;
    private String password;
    private String orgUnit;
}

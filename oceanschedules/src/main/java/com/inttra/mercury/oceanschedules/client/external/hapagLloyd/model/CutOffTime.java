package com.inttra.mercury.oceanschedules.client.external.hapagLloyd.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class CutOffTime {
    private String cutOffDateTimeCode;
    private String cutOffDateTime;
}

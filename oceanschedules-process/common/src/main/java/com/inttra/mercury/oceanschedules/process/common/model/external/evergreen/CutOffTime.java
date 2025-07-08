package com.inttra.mercury.oceanschedules.process.common.model.external.evergreen;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;


@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class CutOffTime {
    @JsonProperty("cutOffDateTimeCode")
    private String cutOffDateTimeCode;
    @JsonProperty("cutOffDateTime")
    private String cutOffDateTime;
}

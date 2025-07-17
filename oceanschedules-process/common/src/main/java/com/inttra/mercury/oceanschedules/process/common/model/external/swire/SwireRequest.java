package com.inttra.mercury.oceanschedules.process.common.model.external.swire;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class SwireRequest {
    @JsonProperty("values")
    private SwireRequestValues values;
}

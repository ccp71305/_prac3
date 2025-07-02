package com.inttra.mercury.oceanschedules.process.common.model.external.neptune;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.ArrayList;

/**
 * NEPTUNE response payload
 */

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class NeptuneResponse {
    @JsonProperty("FUNRESPONSE")
    ArrayList<Funresponse> funresponse;
    String status;
}
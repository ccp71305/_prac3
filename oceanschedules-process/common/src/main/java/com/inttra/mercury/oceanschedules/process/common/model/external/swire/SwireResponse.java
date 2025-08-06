package com.inttra.mercury.oceanschedules.process.common.model.external.swire;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.ArrayList;

/**
 * SWIRE response payload
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class SwireResponse {
    String status;
    @JsonProperty("FUNRESPONSE")
    ArrayList<Funresponse> funresponse;
}
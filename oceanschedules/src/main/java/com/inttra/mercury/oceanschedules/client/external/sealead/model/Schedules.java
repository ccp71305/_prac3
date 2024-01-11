package com.inttra.mercury.oceanschedules.client.external.sealead.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class Schedules {
    @JsonProperty("results")
    private List<Results> results;
}

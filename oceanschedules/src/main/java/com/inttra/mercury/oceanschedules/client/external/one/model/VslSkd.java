package com.inttra.mercury.oceanschedules.client.external.one.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class VslSkd {
    @JsonProperty("direct")
    private List<Schedule> directScheduleList;

    @JsonProperty("transshipment")
    private List<Schedule> transhipmentScheduleList;
}

package com.inttra.mercury.oceanschedules.client.external.spil.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class SpilRequest {
    @JsonProperty(value = "platform")
    private String platform;

    @JsonProperty(value = "un_loadportid")
    private String originPort;

    @JsonProperty(value = "un_discportid")
    private String destinationPort;

    @JsonProperty(value = "start_date")
    private String startDate;

    @JsonProperty(value = "end_date")
    private String endDate;

}

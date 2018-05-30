package com.inttra.mercury.oceanschedules.request.spil;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import lombok.Getter;
import lombok.Setter;

/**
 * Request body for the SPIL schedule api interface
 *
 */
@Getter
@Setter
public class SpilRequestBody implements Serializable {

    @JsonProperty(value = "platform")
    private String platform;

    @JsonProperty(value = "un_loadportid")
    private String unLoadPortId;

    @JsonProperty(value = "un_discportid")
    private String unDiscPortId;

    @JsonProperty(value = "start_date")
    private String startDate;

    @JsonProperty(value = "end_date")
    private String endDate;

}

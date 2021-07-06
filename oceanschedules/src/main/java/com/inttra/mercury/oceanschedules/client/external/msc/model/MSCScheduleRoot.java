package com.inttra.mercury.oceanschedules.client.external.msc.model;

import com.fasterxml.jackson.annotation.*;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class MSCScheduleRoot {
    @JsonProperty("MSCSchedule")
    private MSCScheduleType mscSchedule;
}

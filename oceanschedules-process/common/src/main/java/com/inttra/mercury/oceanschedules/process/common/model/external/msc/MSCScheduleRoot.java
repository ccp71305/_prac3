package com.inttra.mercury.oceanschedules.process.common.model.external.msc;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class MSCScheduleRoot {
    @JsonProperty("MSCSchedule")
    private MSCScheduleType mscSchedule;
}

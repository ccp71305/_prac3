package com.inttra.mercury.booking.carrierspotrates.model.canonical;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.joda.time.DateTime;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ScheduleDetail {
    @JsonProperty
    private String fromLocation;

    @JsonProperty
    private DateTime departureDateTime;

    @JsonProperty
    private String toLocation;

    @JsonProperty
    private DateTime arrivalDateTime;

    @JsonProperty
    private String vessel;

    @JsonProperty
    private String voyageNumber;
}

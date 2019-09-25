package com.inttra.mercury.booking.carrierspotrates.model.mearsk;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@NoArgsConstructor
@AllArgsConstructor

public class Deadline {

    @JsonProperty
    private String deadlineKey;

    @JsonProperty
    private String name;

    @JsonProperty
    private String type;

    @JsonProperty
    private String deadline;
}

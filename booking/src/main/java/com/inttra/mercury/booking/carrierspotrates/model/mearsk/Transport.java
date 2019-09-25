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

public class Transport {

    @JsonProperty
    private String transportMode;

    @JsonProperty
    private Vessel vessel;

    @JsonProperty
    private String tradeLane;

    @JsonProperty
    private String voyageNumber;
}

package com.inttra.mercury.booking.carrierspotrates.model.canonical;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SaveSpotRateRef {

    @JsonProperty
    String inttraReference;

    @JsonProperty
    String spotRateId;

    @JsonProperty
    String priceId;

    @JsonProperty
    String carrierId;
}

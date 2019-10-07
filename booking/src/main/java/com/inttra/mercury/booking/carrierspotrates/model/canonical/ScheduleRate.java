package com.inttra.mercury.booking.carrierspotrates.model.canonical;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ScheduleRate {

    @JsonProperty
    private Schedule schedule;

    @JsonProperty
    private List<Price> prices;

    @JsonProperty
    private long totalPriceUSD;

    @JsonProperty
    private long totalBaseOceanFreightPriceUSD;

}

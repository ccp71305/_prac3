package com.inttra.mercury.rates.spot.model.canonical;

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
    
    @JsonProperty
    private boolean rollable;
    
    @JsonProperty
    private List<DetentionAndDemurrage> detentionAndDemurrageList;
    
    @JsonProperty
    private List<Penalties> penaltiesList;

}

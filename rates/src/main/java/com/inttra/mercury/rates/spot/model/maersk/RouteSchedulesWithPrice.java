package com.inttra.mercury.rates.spot.model.maersk;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RouteSchedulesWithPrice {
    @JsonProperty
    private RouteScheduleFull routeScheduleFull;
    
    @JsonProperty
    private List<ImportDnDConditions> importDnDConditions;
    
    @JsonProperty
    private List<PenaltyFees> penaltyFees;

    @JsonProperty
    private Price price;
    
    @JsonProperty
    private boolean rollableOptionEnabled;
}


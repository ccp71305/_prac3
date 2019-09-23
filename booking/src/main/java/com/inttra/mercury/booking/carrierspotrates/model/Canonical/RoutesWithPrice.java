package com.inttra.mercury.booking.carrierspotrates.model.Canonical;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.inttra.mercury.booking.carrierspotrates.model.Price;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@NoArgsConstructor
@AllArgsConstructor

public class RoutesWithPrice {

    @JsonProperty
    private RouteSchedule routeSchedule;

    @JsonProperty
    private Price price;
}

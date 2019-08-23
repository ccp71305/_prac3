package com.inttra.mercury.booking.carrierspotrates.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@NoArgsConstructor
@AllArgsConstructor

public class RouteSchedulesWithPrice {
    private RouteScheduleFull routeScheduleFull;
    private Price price;
}

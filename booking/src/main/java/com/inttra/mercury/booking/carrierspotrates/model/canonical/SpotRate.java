package com.inttra.mercury.booking.carrierspotrates.model.canonical;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.inttra.mercury.booking.carrierspotrates.model.Container;
import com.inttra.mercury.booking.carrierspotrates.model.RouteSchedulesWithPrice;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SpotRate {

    @JsonProperty
    private long offerId;

    @JsonProperty
    private String carrierScac;

    @JsonProperty
    private String originUnloc;

    @JsonProperty
    private String destinationUnloc;

    @JsonProperty
    private Date validFromDate;

    @JsonProperty
    private Date validToDate;

    @JsonProperty
    private List<Container> containers;

    @JsonProperty
    private List<RouteSchedulesWithPrice> routeSchedulesWithPrices;

    @JsonProperty
    private String termsAndConditionsUrl;

}

package com.inttra.mercury.booking.carrierspotrates.model.canonical;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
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
public class SpotRates {

    @JsonProperty
    private String spotRateId;

    @JsonProperty
    private String carrierScac;

    @JsonProperty
    private String carrierName;

    @JsonProperty
    private String originUnloc;

    @JsonProperty
    private String originDisplayName;

    @JsonProperty
    private String destinationUnloc;

    @JsonProperty
    private String destinationDisplayName;

    @JsonProperty
    private Date validFromDate;

    @JsonProperty
    private Date validToDate;

    @JsonProperty
    private List<ScheduleRate> scheduleRates;

    @JsonProperty
    private String termsAndConditionsUrl;

    @JsonProperty
    private String customerSupportUrl;

}

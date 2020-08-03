package com.inttra.mercury.rates.spot.model.maersk;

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
public class ChargePerDiem {
  @JsonProperty
  private Integer startDayOfCharge;
  
  @JsonProperty
  private Integer endDayOfCharge;
  
  @JsonProperty
  private int chargePerDiem;
  
  @JsonProperty
  private String currencyOfCharge;
}

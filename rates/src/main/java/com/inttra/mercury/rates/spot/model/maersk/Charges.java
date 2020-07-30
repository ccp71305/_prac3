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
public class Charges {
  @JsonProperty
  private String penaltyType;
  
  @JsonProperty
  private int chargeFee;
  
  @JsonProperty
  private String displayName;
}

package com.inttra.mercury.rates.spot.model.canonical;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PenaltyCharge {
  @JsonProperty
  private String penaltyType;
  
  @JsonProperty
  private long chargeFee;
  
  @JsonProperty
  private String penaltyDisplayName;
  
}

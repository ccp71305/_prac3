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
public class PerDiemCharge {
  @JsonProperty
  private Integer startDay;
  
  @JsonProperty
  private Integer endDay;
  
  @JsonProperty
  private int chargePerDay;
  
  @JsonProperty
  private String chargeCurrency;
}

package com.inttra.mercury.rates.spot.model.maersk;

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
public class PenaltyFees {
  @JsonProperty
  private String containerSizeType;
  
  @JsonProperty
  private String currency;
  
  @JsonProperty(value = "charges")
  private List<Charges> penaltyCharges;
}

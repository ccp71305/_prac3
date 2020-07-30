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
public class ImportDnDConditions {
  @JsonProperty
  private String direction;
  
  @JsonProperty
  private String chargeType;
  
  @JsonProperty
  private String containerSizeType;
  
  @JsonProperty
  private String commodity;
  
  @JsonProperty
  private String freetimeStartEvent;
  
  @JsonProperty
  private int freetimeGrantInDays;
  
  @JsonProperty
  private String rkstCode;
  
  @JsonProperty
  private List<ChargePerDiem> chargePerDiemAfterFreetime;
  
  @JsonProperty
  private String displayName;
}

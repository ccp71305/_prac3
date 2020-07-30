package com.inttra.mercury.rates.spot.model.canonical;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DetentionAndDemurrage {
  @JsonProperty
  private String displayName;
  
  @JsonProperty
  private DndChargeType chargeType;
  
  @JsonProperty
  private DndDirection direction;
  
  @JsonProperty
  private String commodity;
  
  @JsonProperty
  private String containerSizeType;
  
  @JsonProperty
  private int freeTimeInDays;
  
  @JsonProperty
  private String freeTimeStartEvent;
  
  @JsonProperty
  private List<PerDiemCharge> perDiemChargeList;
}

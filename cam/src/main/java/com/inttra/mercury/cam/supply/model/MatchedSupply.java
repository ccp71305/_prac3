package com.inttra.mercury.cam.supply.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.cam.supply.model.Supply;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class MatchedSupply {

    private List<List<Supply>> allocationPreferenceMatches;

    private List<Supply> coastalRegionMatches;

    private List<Supply> countryMatches;

}

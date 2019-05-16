package com.inttra.mercury.cfast.networkclients.continent;

import com.inttra.mercury.cfast.dashboards.util.Continent;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CountryToContinent {
    private int countryId;
    private Continent continentCode;
}

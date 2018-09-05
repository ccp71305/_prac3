package com.inttra.mercury.cfast.networkclients.continent;

import com.inttra.mercury.cfast.dashboards.util.Continent;
import lombok.Data;

@Data
public class CountryToContinent {
    private int countryId;
    private Continent continentCode;
}

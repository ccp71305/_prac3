package com.inttra.mercury.carrierservice.model;

import com.inttra.mercury.geography.model.Continent;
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

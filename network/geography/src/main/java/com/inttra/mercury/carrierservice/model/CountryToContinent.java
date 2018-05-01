package com.inttra.mercury.carrierservice.model;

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

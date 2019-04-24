package com.inttra.mercury.cam.core.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CountryToContinent {
    private int countryId;
    private String continentCode;
}

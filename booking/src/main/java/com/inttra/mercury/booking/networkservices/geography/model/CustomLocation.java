package com.inttra.mercury.booking.networkservices.geography.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class CustomLocation {
    private Integer id;
    private String unlocCode;
    private String standardName;
    private Integer countryReference;
    private String countryName;
    private String subdivisionName;
}

package com.inttra.mercury.oceanschedules.rto.geography;


import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.inttra.mercury.model.Identifier;
import lombok.Data;

import java.util.List;

// TODO : remove this class duplicate with geography project

@Data
public class Geography {

    @JsonProperty(value="locationId")
    private int locationId;

    @JsonProperty(value="locationName")
    private String locationName;

    @JsonProperty(value="subdivisionName")
    private String subdivisionName;

    @JsonProperty(value="countryName")
    private String countryName;

    @JsonIgnore
    private List<Identifier<LocationIdentifierType>> identifiers;

}

enum LocationIdentifierType {
    ISO3166Alpha2,
    ISO3166Alpha3,
    ISO3166Alpha5
}

enum CountryIdentifierType {
    ISOAlpha2,
    ISOAlpha3,
    ISONumericUNM49
}

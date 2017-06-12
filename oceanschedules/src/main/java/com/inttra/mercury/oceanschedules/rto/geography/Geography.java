package com.inttra.mercury.oceanschedules.rto.geography;


import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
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

    @JsonProperty(value="unLocode")
    private String unLocode;

    // TODO remove attribute in favor of named unLocode
    @JsonIgnore
    private List<Identifier<LocationIdentifierType>> identifiers;

}
enum LocationIdentifierType {
    UNLOCODE
}

enum CountryIdentifierType {
    ISOAlpha2,
    ISOAlpha3,
    ISONumericUNM49
}

package com.inttra.mercury.manage.geography.model;

import com.google.common.base.Strings;
import com.inttra.mercury.geography.model.CountryIdentifierType;
import com.inttra.mercury.geography.model.LocationIdentifierType;
import com.inttra.mercury.geography.model.SubdivisionIdentifierType;
import lombok.Getter;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public enum GeographyType {
    Country(CountryIdentifierType.ISOAlpha2.name(),
            CountryIdentifierType.ISOAlpha3.name(),
            CountryIdentifierType.ISONumericUNM49.name()),
    Subdivision(SubdivisionIdentifierType.ISO3166_2.name()),
    Location(LocationIdentifierType.UNLOCODE.name(),
            LocationIdentifierType.ISO3166Alpha2.name(),
            LocationIdentifierType.ISO3166Alpha3.name(),
            LocationIdentifierType.ISO3166Alpha5.name());

    @Getter
    private List<String> identifiers;

    private GeographyType(String... identifiers) {
        this.identifiers = Arrays.asList(identifiers).stream().filter(identifier -> !Strings.isNullOrEmpty(identifier)).collect(Collectors.toList());
    }
}

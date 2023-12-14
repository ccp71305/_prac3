package com.inttra.mercury.manage.geography.model;

import com.google.common.base.Strings;
import com.inttra.mercury.geography.model.CountryIdentifierType;
import com.inttra.mercury.geography.model.LocationIdentifierType;
import com.inttra.mercury.geography.model.SubdivisionIdentifierType;
import lombok.Getter;

import jakarta.validation.constraints.NotNull;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import static com.inttra.mercury.manage.geography.model.Constants.COUNTRY_SHEET_NAME;
import static com.inttra.mercury.manage.geography.model.Constants.LOCATION_SHEET_NAME;
import static com.inttra.mercury.manage.geography.model.Constants.SUBDIVISION_SHEET_NAME;

public enum GeographyType {
    Country(COUNTRY_SHEET_NAME, CountryDetail.class, CountryIdentifierType.ISOAlpha2.name(),
            CountryIdentifierType.ISOAlpha3.name(),
            CountryIdentifierType.ISONumericUNM49.name()),
    Subdivision(SUBDIVISION_SHEET_NAME, SubdivisionDetail.class, SubdivisionIdentifierType.ISO3166_2.name()),
    Location(LOCATION_SHEET_NAME, LocationDetail.class,
            LocationIdentifierType.UNLOCODE.name(),
            LocationIdentifierType.ISO3166Alpha2.name(),
            LocationIdentifierType.ISO3166Alpha3.name(),
            LocationIdentifierType.ISO3166Alpha5.name());

    @Getter
    private String excelSheetName;

    @Getter
    private Class<?> mappingHeaderClass;

    @Getter
    private List<String> identifiers;


    private GeographyType(String excelSheetName, @NotNull Class<?> mappingHeaderClass, String... identifiers) {
        this.excelSheetName = excelSheetName;
        this.identifiers = Arrays.asList(identifiers).stream().filter(identifier -> !Strings.isNullOrEmpty(identifier)).collect(Collectors.toList());
        this.mappingHeaderClass = mappingHeaderClass;
    }
}

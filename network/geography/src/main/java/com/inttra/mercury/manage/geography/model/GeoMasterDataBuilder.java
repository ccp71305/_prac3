package com.inttra.mercury.manage.geography.model;

import com.inttra.mercury.geography.model.Country;
import com.inttra.mercury.geography.model.CountryIdentifierType;
import com.inttra.mercury.geography.model.GeographyIdentifier;
import com.inttra.mercury.geography.model.Location;
import com.inttra.mercury.geography.model.LocationFunction;
import com.inttra.mercury.geography.model.LocationIdentifierType;
import com.inttra.mercury.geography.model.Subdivision;
import com.inttra.mercury.geography.model.SubdivisionIdentifierType;
import com.inttra.mercury.model.Aka;

import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class GeoMasterDataBuilder {

    public static Country buildCountry(GeographyStagingDetail detail) {
        if (GeographyActionType.DELETE.equals(detail.getGeographyActionType())) {
            return Country.builder().id((detail.getCountryId() != null) ? detail.getCountryId() : 0).build();
        }
        List<GeographyIdentifier<CountryIdentifierType>> identifiers = detail.getIdentifiers().stream()
                .map(stgIdentifier -> stgIdentifier.getCountryIdentifier())
                .filter(Optional::isPresent)
                .map(Optional::get)
                .collect(Collectors.toList());
        List<Aka> aka = detail.getAlternateNames().stream()
                .map(str -> Aka.builder().value(str).build())
                .collect(Collectors.toList());
        return Country.builder()
                .id((detail.getCountryId() != null) ? detail.getCountryId() : 0)
                .standardName(detail.getStandardName())
                .status(detail.getStatus())
                .identifiers(identifiers)
                .aka(aka)
                .createdBy(detail.getCreatedBy())
                .createdDateUtc(detail.getCreatedDate())
                .lastModifiedBy(detail.getLastModifiedBy())
                .lastModifiedDateUtc(detail.getLastModifiedDate())
                .build();
    }

    public static Subdivision buildSubdivision(GeographyStagingDetail detail) {
        if (GeographyActionType.DELETE.equals(detail.getGeographyActionType())) {
            return Subdivision.builder().id((detail.getSubdivisionId() != null) ? detail.getSubdivisionId() : 0).build();
        }
        List<GeographyIdentifier<SubdivisionIdentifierType>> identifiers = detail.getIdentifiers().stream()
                .map(stgIdentifier -> stgIdentifier.getSubdivisionIdentifier())
                .filter(Optional::isPresent)
                .map(Optional::get)
                .collect(Collectors.toList());
        List<Aka> aka = detail.getAlternateNames().stream()
                .map(str -> Aka.builder().value(str).build())
                .collect(Collectors.toList());
        return Subdivision.builder()
                .id((detail.getSubdivisionId() != null) ? detail.getSubdivisionId() : 0)
                .countryReference((detail.getCountryId() != null && detail.getCountryId() != 0) ? detail.getCountryId() : null)
                .standardName(detail.getStandardName())
                .status(detail.getStatus())
                .identifiers(identifiers)
                .aka(aka)
                .createdBy(detail.getCreatedBy())
                .createdDateUtc(detail.getCreatedDate())
                .lastModifiedBy(detail.getLastModifiedBy())
                .lastModifiedDateUtc(detail.getLastModifiedDate())
                .build();
    }

    public static Location buildLocation(GeographyStagingDetail detail) {
        if (GeographyActionType.DELETE.equals(detail.getGeographyActionType())) {
          return Location.builder().id((detail.getLocationId() != null) ? detail.getLocationId() : 0).build();
        }
        List<GeographyIdentifier<LocationIdentifierType>> identifiers = detail.getIdentifiers().stream()
                .map(stgIdentifier -> stgIdentifier.getLocationIdentifier(GeographyType.Location, detail.getLocationId()))
                .filter(Optional::isPresent)
                .map(Optional::get)
                .collect(Collectors.toList());
        identifiers.forEach(i -> {
            i.setEffectiveFromUtc(new Date());
        });
        List<Aka> aka = detail.getAlternateNames().stream()
                .map(str -> Aka.builder().value(str).build())
                .collect(Collectors.toList());
        List<LocationFunction> functions = detail.getFunctionCodes().stream()
                .map(code -> LocationFunction.builder()
                        .locationReferenceId((detail.getLocationId() != null) ? detail.getLocationId() : 0)
                        .functionCode(code.getCode()).build())
                .collect(Collectors.toList());
        return Location.builder()
                .id((detail.getLocationId() != null) ? detail.getLocationId() : 0)
                .countryReference( (detail.getCountryId() != null && detail.getCountryId() != 0) ? detail.getCountryId() : null)
                .subdivisionReference( (detail.getSubdivisionId() != null && detail.getSubdivisionId() != 0) ? detail.getSubdivisionId() : null)
                .standardName(detail.getStandardName())
                .status(detail.getStatus())
                .identifiers(identifiers)
                .aka(aka)
                .functions(functions)
                .createdBy(detail.getCreatedBy())
                .createdDateUtc(detail.getCreatedDate())
                .lastModifiedBy(detail.getLastModifiedBy())
                .lastModifiedDateUtc(detail.getLastModifiedDate())
                .build();
    }
}

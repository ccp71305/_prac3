package com.inttra.mercury.manage.geography.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.geography.model.CountryIdentifierType;
import com.inttra.mercury.geography.model.LocationIdentifierType;
import com.inttra.mercury.geography.model.SubdivisionIdentifierType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown=true)
public class GeographyIdentifier {

    private int id;

    @NotNull
    private String type;

    @NotEmpty
    private String value;

    @JsonIgnore
    public Optional<com.inttra.mercury.geography.model.GeographyIdentifier<CountryIdentifierType>> getCountryIdentifier(GeographyType geographyType) {
        if(GeographyType.Country.equals(geographyType)) {
            com.inttra.mercury.geography.model.GeographyIdentifier<CountryIdentifierType> identifier = new com.inttra.mercury.geography.model.GeographyIdentifier<>();
            identifier.setType(CountryIdentifierType.valueOf(type));
            identifier.setValue(value);
            return Optional.ofNullable(identifier);
        }
        return Optional.empty();
    }

    @JsonIgnore
    public Optional<com.inttra.mercury.geography.model.GeographyIdentifier<SubdivisionIdentifierType>> getSubdivisionIdentifier(GeographyType geographyType) {
        if(GeographyType.Subdivision.equals(geographyType)) {
            com.inttra.mercury.geography.model.GeographyIdentifier<SubdivisionIdentifierType> identifier = new com.inttra.mercury.geography.model.GeographyIdentifier<>();
            identifier.setType(SubdivisionIdentifierType.valueOf(type));
            identifier.setValue(value);
            return Optional.ofNullable(identifier);
        }
        return Optional.empty();
    }

    @JsonIgnore
    public Optional<com.inttra.mercury.geography.model.GeographyIdentifier<LocationIdentifierType>> getLocationIdentifier(GeographyType geographyType) {
        if(GeographyType.Location.equals(geographyType)) {
            com.inttra.mercury.geography.model.GeographyIdentifier<LocationIdentifierType> identifier = new com.inttra.mercury.geography.model.GeographyIdentifier<>();
            identifier.setType(LocationIdentifierType.valueOf(type));
            identifier.setValue(value);
            return Optional.ofNullable(identifier);
        }
        return Optional.empty();
    }

    @JsonIgnore
    public static List<GeographyIdentifier> getCountryIdentifier(List<com.inttra.mercury.geography.model.GeographyIdentifier<CountryIdentifierType>> identifier) {
        return identifier
                .stream()
                .map(stgIdentifier -> Optional.ofNullable(GeographyIdentifier.builder()
                                                                  .type(stgIdentifier.getType().name())
                                                                  .value(stgIdentifier.getValue())
                                                                  .build()))
                .filter(Optional::isPresent)
                .map(Optional::get)
                .collect(Collectors.toList());
    }

    public static List<GeographyIdentifier> getSubDivisionIdentifier(List<com.inttra.mercury.geography.model.GeographyIdentifier<SubdivisionIdentifierType>> identifier) {
        return identifier
                .stream()
                .map(stgIdentifier -> Optional.ofNullable(GeographyIdentifier.builder()
                                                                  .type(stgIdentifier.getType().name())
                                                                  .value(stgIdentifier.getValue())
                                                                  .build()))
                .filter(Optional::isPresent)
                .map(Optional::get)
                .collect(Collectors.toList());
    }

    public static List<GeographyIdentifier> getLocationIdentifier(List<com.inttra.mercury.geography.model.GeographyIdentifier<LocationIdentifierType>> identifier) {
        return identifier
                .stream()
                .map(stgIdentifier -> Optional.ofNullable(GeographyIdentifier.builder()
                                                                  .type(stgIdentifier.getType().name())
                                                                  .value(stgIdentifier.getValue())
                                                                  .build()))
                .filter(Optional::isPresent)
                .map(Optional::get)
                .collect(Collectors.toList());
    }
}

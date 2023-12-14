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

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.Arrays;
import java.util.Optional;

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
    public Optional<com.inttra.mercury.geography.model.GeographyIdentifier<CountryIdentifierType>> getCountryIdentifier() {
        // Type value matches Country IdentifierType value
        if(Arrays.stream(CountryIdentifierType.values()).anyMatch(value -> value.name().equalsIgnoreCase(this.type))) {
            com.inttra.mercury.geography.model.GeographyIdentifier<CountryIdentifierType> identifier = new com.inttra.mercury.geography.model.GeographyIdentifier<>();
            identifier.setType(CountryIdentifierType.valueOf(type));
            identifier.setValue(value);
            return Optional.ofNullable(identifier);
        }
        return Optional.empty();
    }

    @JsonIgnore
    public Optional<com.inttra.mercury.geography.model.GeographyIdentifier<SubdivisionIdentifierType>> getSubdivisionIdentifier() {
        if(Arrays.stream(SubdivisionIdentifierType.values()).anyMatch(value -> value.name().equalsIgnoreCase(this.type))) {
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
    public Optional<com.inttra.mercury.geography.model.GeographyIdentifier<LocationIdentifierType>> getLocationIdentifier(GeographyType geographyType, Integer locationReferenceId) {
        if(GeographyType.Location.equals(geographyType)) {
            com.inttra.mercury.geography.model.GeographyIdentifier<LocationIdentifierType> identifier = new com.inttra.mercury.geography.model.GeographyIdentifier<>();
            identifier.setType(LocationIdentifierType.valueOf(type));
            identifier.setValue(value);
            if (locationReferenceId != null) {
                identifier.setParentId(locationReferenceId);
            }
            return Optional.ofNullable(identifier);
        }
        return Optional.empty();
    }
}

package com.inttra.atlantida.network.country;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Optional;


@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class SimpleCountry implements Country {
    private int id;
    private String standardName;
    private List<CountryIdentifier> identifiers;

    @JsonIgnore
    public Optional<String> getAlphaCode() {
        if (identifiers != null) {
            return identifiers.stream()
                    .filter(countryIdentifier -> CountryIdentifierType.ISOAlpha2.name()
                            .equals(countryIdentifier.getType()))
                    .map(CountryIdentifier::getValue)
                    .findFirst();
        }
        return Optional.empty();
    }
}

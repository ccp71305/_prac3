package com.inttra.atlantida.network.country;

import java.util.List;
import java.util.Optional;

public interface Country {
    int getId();

    String getStandardName();

    List<? extends CountryIdentifier> getIdentifiers();


    default Optional<String> getAlphaCode() {
        if (getIdentifiers() != null) {
            return getIdentifiers().stream()
                    .filter(countryIdentifier -> CountryIdentifierType.ISOAlpha2 == countryIdentifier.getType())
                    .map(CountryIdentifier::getValue)
                    .findFirst();
        }
        return Optional.empty();
    }
}

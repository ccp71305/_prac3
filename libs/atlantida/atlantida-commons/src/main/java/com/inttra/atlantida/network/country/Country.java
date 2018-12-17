package com.inttra.atlantida.network.country;

import java.util.List;

public interface Country {
    int getId();

    String getStandardName();

    List<CountryIdentifier> getIdentifiers();
}

package com.inttra.mercury.rates.infrastructure.validation.location;

import com.google.inject.Singleton;
import com.inttra.mercury.rates.domain.model.Location;
import com.inttra.mercury.rates.infrastructure.GeographyClient;
import com.inttra.mercury.rates.infrastructure.ValidationInterface;

import javax.inject.Inject;

@Singleton
public class RatesLocationValidation implements ValidationInterface<Location> {
    private final GeographyClient geographyClient;

    @Inject
    public RatesLocationValidation(GeographyClient geographyClient) {
        this.geographyClient = geographyClient;
    }

    @Override
    public boolean validate(Location value) {
        return geographyClient.getByUnlocCode(value.getUnloCode()).isPresent();
    }
}

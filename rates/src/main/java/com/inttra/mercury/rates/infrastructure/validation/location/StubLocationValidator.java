package com.inttra.mercury.rates.infrastructure.validation.location;

import com.inttra.mercury.rates.domain.model.Location;
import com.inttra.mercury.rates.infrastructure.ValidationInterface;

public class StubLocationValidator implements ValidationInterface<Location> {

    @Override
    public boolean validate(Location value) {
        return true;
    }
}

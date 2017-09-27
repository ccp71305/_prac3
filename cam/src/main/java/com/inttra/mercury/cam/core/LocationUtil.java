package com.inttra.mercury.cam.core;

import com.inttra.mercury.cam.core.model.Location;
import com.inttra.mercury.cam.core.model.LocationIdentifier;

import java.util.Optional;

import static com.google.common.base.Preconditions.checkNotNull;

public class LocationUtil {

    public static Optional<String> getIdentifier(final Location location, final String identifierType) {
        checkNotNull(identifierType);
        if (location != null && location.getIdentifiers() != null) {
            for (LocationIdentifier li : location.getIdentifiers()) {
                if (identifierType.equals(li.getType())) {
                    return Optional.ofNullable(li.getValue());
                }
            }
        }
        return Optional.empty();
    }
}

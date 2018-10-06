package com.inttra.mercury.rates.commons.infrastructure.external.geography;

public class GeographyNotFoundException extends RuntimeException {
    GeographyNotFoundException(String message) {
        super(message);
    }
}

package com.inttra.mercury.rates.commons.infrastructure.external.country;

public class CountryNotFoundException extends RuntimeException {
    CountryNotFoundException(String message) {
        super(message);
    }
}

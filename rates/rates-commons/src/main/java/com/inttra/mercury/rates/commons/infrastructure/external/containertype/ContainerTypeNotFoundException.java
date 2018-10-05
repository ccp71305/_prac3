package com.inttra.mercury.rates.commons.infrastructure.external.containertype;

public class ContainerTypeNotFoundException extends RuntimeException {
    ContainerTypeNotFoundException(String message) {
        super(message);
    }
}

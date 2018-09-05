package com.inttra.mercury.rates.commons.infrastructure.repository;

import com.amazonaws.services.dynamodbv2.model.ConditionalCheckFailedException;

public class StaleDataException extends RuntimeException {
    StaleDataException(ConditionalCheckFailedException ex) {
        super(ex);
    }
}

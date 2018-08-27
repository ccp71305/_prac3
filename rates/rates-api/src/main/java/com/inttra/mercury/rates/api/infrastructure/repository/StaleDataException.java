package com.inttra.mercury.rates.api.infrastructure.repository;

import com.amazonaws.services.dynamodbv2.model.ConditionalCheckFailedException;

public class StaleDataException extends RuntimeException {
    StaleDataException(ConditionalCheckFailedException e) {
        super(e);
    }
}

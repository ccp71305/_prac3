package com.inttra.mercury.cam.core.exceptions;

/**
 * Can be thrown when an update of data (e.g. Customer, Contract, ...) based
 * on a stale version occurs (optimistic locking). For example due to updating
 * data twice whilst not retrieving the updated version after the first update.
 */
public class StaleDataException extends RuntimeException {
    public StaleDataException(String message) {
        super(message);
    }
}

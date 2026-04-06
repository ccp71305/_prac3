package com.inttra.mercury.booking.exceptions;

/**
 * Exception thrown when a DynamoDB record is not found.
 * <p>
 * This is a local replacement for {@code com.inttra.mercury.dynamo.respository.exception.DBRecordNotFoundException}
 * from the legacy dynamo-client library (AWS SDK 1.x), which has been removed from production dependencies.
 * </p>
 *
 * @since 1.0
 */
public class DBRecordNotFoundException extends RuntimeException {

    public DBRecordNotFoundException(String message) {
        super(message);
    }
}

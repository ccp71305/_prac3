package com.inttra.mercury.connectors.db.mongo;

import com.github.fakemongo.Fongo;
import com.google.inject.Singleton;

/**
 * Mongo DB Connector Class
 * Notes:
 * Exception Handling needs to be implemented,
 * Mongo DB URL & DB Name needs to be externalized/ parameterized as needed
 * More methods need to be implemented
 */
@Singleton
public class FakeMongoTransact extends Transact {

    // Mongo DB details (Need to Externalize)
    private static final String MONGODB_URI = "mongodb://localhost:27017";
    private static String MONGODB_Name = "MercurySpike";

    public FakeMongoTransact() {
        database = new Fongo("My Fongo Database").getDatabase(MONGODB_Name);
    }

    @Override
    public boolean isReachable() {
        return true;
    }
}

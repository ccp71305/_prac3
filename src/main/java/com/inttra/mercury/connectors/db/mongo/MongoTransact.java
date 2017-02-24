package com.inttra.mercury.connectors.db.mongo;

import com.google.inject.Singleton;
import com.mongodb.MongoClient;
import com.mongodb.MongoClientURI;

/**
 * Mongo DB Connector Class
 * Notes:
 * Exception Handling needs to be implemented,
 * Mongo DB URL & DB Name needs to be externalized/ parameterized as needed
 * More methods need to be implemented
 */
@Singleton
public class MongoTransact extends Transact {

    // Mongo DB details (Need to Externalize)
    private static final String MONGODB_URI = "mongodb://localhost:27017";
    private static String MONGODB_Name = "MercurySpike";


    public MongoTransact() {
        database = new MongoClient(new MongoClientURI(MONGODB_URI)).getDatabase(MONGODB_Name);
    }
}

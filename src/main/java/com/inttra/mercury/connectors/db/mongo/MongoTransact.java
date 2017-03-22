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
    private final MongoClient client;

    public MongoTransact() {
        client = new MongoClient(new MongoClientURI(MONGODB_URI));
        database = client.getDatabase(MONGODB_Name);
    }

    @Override
    public boolean isReachable() {
        final Boolean[] result = {false};
        Runnable task2 = () -> {
            try {
                Object o = client.getAddress();
                result[0] = true;
            } catch (Exception ex) {
                result[0] = false;
            }
        };
        Thread t = new Thread(task2);
        t.start();

        try {
            t.join(1000);
            return result[0];
        } catch (InterruptedException e) {
            return false;
        }
    }
}

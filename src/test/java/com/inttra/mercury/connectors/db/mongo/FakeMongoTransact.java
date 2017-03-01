package com.inttra.mercury.connectors.db.mongo;

import com.github.fakemongo.Fongo;
import com.google.inject.Singleton;
import com.inttra.mercury.connectors.db.mongo.Transact;


/**
 * Mongo DB Connector Class
 * Notes:
 * Exception Handling needs to be implemented,
 * Mongo DB URL & DB Name needs to be externalized/ parameterized as needed
 * More methods need to be implemented
 */
@Singleton
public class FakeMongoTransact extends Transact {

  private static String MONGODB_Name = "MercurySpike";

  public FakeMongoTransact() {
    database = new Fongo("My Fongo Database").getDatabase(MONGODB_Name);
  }
}
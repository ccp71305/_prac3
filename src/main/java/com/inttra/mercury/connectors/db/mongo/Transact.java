package com.inttra.mercury.connectors.db.mongo;

import static com.mongodb.client.model.Filters.eq;

import com.mongodb.MongoClient;
import com.mongodb.MongoClientURI;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoCursor;
import com.mongodb.client.MongoDatabase;
import java.util.ArrayList;
import java.util.List;
import org.bson.Document;

/**
 * Mongo DB Connector Class
 * Notes:
 * Exception Handling needs to be implemented,
 * Mongo DB URL & DB Name needs to be externalized/ parameterized as needed
 * More methods need to be implemented
 *
 * <p>Created by rnd001 on 1/31/2017.</p>
 */
public class Transact {

  // Mongo DB details (Need to Externalize)
  private static final String MONGODB_URI = "mongodb://localhost:27017";
  private static String MONGODB_Name = "MercurySpike";
  private static MongoDatabase database = null;


  /**
   * Initializes the Connection to Mongo DB
   * Connection Parameters from Application Properties.
   */
  private static void initialize() {
    database = new MongoClient(new MongoClientURI(MONGODB_URI)).getDatabase(MONGODB_Name);
  }

  static {
    initialize();
  }

  /**
   * Inserts a document into a Mongo Collection.
   *
   * @param collection name
   * @return 0
   */
  public int insertDocument(String collection, Document document) {

    System.out.println(collection + " >>> " + document.toString());

    MongoCollection<Document> mongoCollection = database.getCollection(collection);
    mongoCollection.insertOne(document);
    return 0;
  }


  /**
   * Inserts array of documents in to a Mongo Collection.
   *
   * @param collection name
   * @return 0
   */
  public int insertDocumentArray(String collection, List<Document> documents) {
    MongoCollection<Document> mongoCollection = database.getCollection(collection);
    mongoCollection.insertMany(documents);
    return 0;
  }

  /**
   * Gets the count of documents.
   *
   * @param collection name
   * @return document count
   */
  public long getDocumentCount(String collection) {
    return database.getCollection(collection).count();
  }

  /**
   * Get All the documents in a collection
   *
   * @param collection name
   * @return List (org.bson.Document)
   */
  public List<Document> getAllDocuments(String collection) {
    MongoCollection<Document> mongoCollection = database.getCollection(collection);
    List<Document> documents = new ArrayList<Document>();

    MongoCursor<Document> cursor = mongoCollection.find().iterator();
    try {
      while (cursor.hasNext()) {
        documents.add(cursor.next());
      }
    } finally {
      cursor.close();
    }
    return documents;
  }

  /**
   * Gets document by id from a collection.
   *
   * @param collection name
   * @return List (org.bson.Document)
   */
  public Document getDocumentById(String collection, String documentId) {
    MongoCollection<Document> mongoCollection = database.getCollection(collection);
    Document document = mongoCollection.find(eq("id", documentId)).first();

    return document;
  }

  /**
   * Deletes all the documents in a collection.
   *
   * @param collection name
   * @return deleted count
   */
  public long deleteAllDocumentsInCollection(String collection) {
    MongoCollection<Document> mongoCollection = database.getCollection(collection);
    return mongoCollection.deleteMany(new Document()).getDeletedCount();
  }

}

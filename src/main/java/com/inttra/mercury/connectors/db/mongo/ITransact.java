package com.inttra.mercury.connectors.db.mongo;

import org.bson.Document;

import java.util.List;

@Deprecated
public interface ITransact {

    int insertDocument(String collection, Document document);


    /**
     * Inserts array of documents in to a Mongo Collection.
     *
     * @param collection name
     * @return 0
     */
    int insertDocumentArray(String collection, List<Document> documents);

    /**
     * Gets the count of documents.
     *
     * @param collection name
     * @return document count
     */
    long getDocumentCount(String collection);

    /**
     * Get All the documents in a collection
     *
     * @param collection name
     * @return List (org.bson.Document)
     */
    List<Document> getAllDocuments(String collection);

    /**
     * Gets document by id from a collection.
     *
     * @param collection name
     * @return List (org.bson.Document)
     */
    Document getDocumentById(String collection, String documentId);

    /**
     * Deletes all the documents in a collection.
     *
     * @param collection name
     * @return deleted count
     */
    long deleteAllDocumentsInCollection(String collection);

    /**
     * Returns true iff the associated database is reachable. Used for Health Checks.
     *
     * @return true iff the associated database is reachable.
     */
    public boolean isReachable();
}

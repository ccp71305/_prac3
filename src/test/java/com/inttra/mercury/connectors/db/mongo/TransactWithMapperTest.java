package com.inttra.mercury.connectors.db.mongo;

import org.bson.Document;
import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;

/**
 * Created by rnd001 on 1/31/2017.
 */
public class TransactWithMapperTest {

    private static Transact transact = null;

    @BeforeClass
    public static void setUp() throws Exception {
        transact = new FakeMongoTransact();
    }

    @AfterClass
    public static void tearDown() throws Exception {
        System.out.println(transact.deleteAllDocumentsInCollection("testCollection"));
    }

    @Test
    public void insertDocument() throws Exception {
        Document doc = new Document("name", "MongoDB")
                .append("type", "database")
                .append("count", 0)
                .append("info", new Document("x", 203).append("y", 102));

        assertEquals(transact.insertDocument("testCollection", doc), 0);
    }

    @Test
    public void insertDocumentArray() throws Exception {
        List<Document> documents = new ArrayList<Document>();
        for (int i = 0; i < 100; i++) {
            Document doc = new Document("name", "MongoDB " + i)
                    .append("type", "database")
                    .append("count", i + 1)
                    .append("info", new Document("x", 203 + i).append("y", 102 + i));
            documents.add(doc);
        }

        assertEquals(transact.insertDocumentArray("testCollection", documents), 0);
    }

    @Test
    public void getDocumentCount() throws Exception {
        assertEquals(transact.getDocumentCount("testCollection"), 101);
    }

    @Test
    public void getAllDocuments() throws Exception {
        for (Document cur : transact.getAllDocuments("testCollection")) {
            System.out.println(cur.toJson());
        }
    }

}
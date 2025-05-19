package com.inttra.mercury.booking.elasticsearch;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class UpdateTest {

    @Test
    public void testDefaultConstructor() {
        Update<String> update = new Update<>();
        assertNull(update.getDoc());
        assertNull(update.getDoc_as_upsert());
    }

    @Test
    public void testConstructorWithDocOnly() {
        String doc = "Test Document";
        Update<String> update = new Update<>(doc);
        assertEquals(doc, update.getDoc());
        assertNull(update.getDoc_as_upsert());
    }

    @Test
    public void testConstructorWithDocAndDocAsUpsert() {
        String doc = "Test Document";
        Boolean docAsUpsert = true;
        Update<String> update = new Update<>(doc, docAsUpsert);
        assertEquals(doc, update.getDoc());
        assertEquals(docAsUpsert, update.getDoc_as_upsert());
    }

    @Test
    public void testSetDoc() {
        Update<String> update = new Update<>();
        String doc = "New Document";
        update.setDoc(doc);
        assertEquals(doc, update.getDoc());
    }

    @Test
    public void testSetDocAsUpsert() {
        Update<String> update = new Update<>();
        update.setDoc_as_upsert(true);
        assertTrue(update.getDoc_as_upsert());
    }

    @Test
    public void testSetDocAsUpsertAllowsNull() {
        Update<String> update = new Update<>();
        update.setDoc_as_upsert(null);
        assertNull(update.getDoc_as_upsert());
    }
}
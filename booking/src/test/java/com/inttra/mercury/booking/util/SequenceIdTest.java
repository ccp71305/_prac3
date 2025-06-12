package com.inttra.mercury.booking.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

class SequenceIdTest {

    @Test
    void defaultConstructor_initializesFieldsToNull() {
        SequenceId sequenceId = new SequenceId();
        assertNull(sequenceId.getKeyId());
        assertNull(sequenceId.getId());
        assertNull(sequenceId.getVersion());
    }

    @Test
    void parameterizedConstructor_initializesFieldsCorrectly() {
        SequenceId sequenceId = new SequenceId("key1", 100L, 1L);
        assertEquals("key1", sequenceId.getKeyId());
        assertEquals(100L, sequenceId.getId());
        assertEquals(1L, sequenceId.getVersion());
    }

    @Test
    void parameterizedConstructorWithoutVersion_initializesFieldsCorrectly() {
        SequenceId sequenceId = new SequenceId("key2", 200L);
        assertEquals("key2", sequenceId.getKeyId());
        assertEquals(200L, sequenceId.getId());
        assertNull(sequenceId.getVersion());
    }

    @Test
    void getHashKey_returnsCorrectKeyId() {
        SequenceId sequenceId = new SequenceId("key3", 300L);
        assertEquals("key3", sequenceId.getHashKey());
    }

    @Test
    void setHashKey_updatesKeyIdCorrectly() {
        SequenceId sequenceId = new SequenceId();
        sequenceId.setHashKey("key4");
        assertEquals("key4", sequenceId.getKeyId());
    }

    @Test
    void getId_returnsCorrectId() {
        SequenceId sequenceId = new SequenceId("key5", 500L);
        assertEquals(500L, sequenceId.getId());
    }

    @Test
    void setId_updatesIdCorrectly() {
        SequenceId sequenceId = new SequenceId();
        sequenceId.setId(600L);
        assertEquals(600L, sequenceId.getId());
    }

    @Test
    void getVersion_returnsCorrectVersion() {
        SequenceId sequenceId = new SequenceId("key6", 700L, 2L);
        assertEquals(2L, sequenceId.getVersion());
    }

    @Test
    void setVersion_updatesVersionCorrectly() {
        SequenceId sequenceId = new SequenceId();
        sequenceId.setVersion(3L);
        assertEquals(3L, sequenceId.getVersion());
    }

    @Test
    void equalsAndHashCode_workCorrectly() {
        SequenceId sequenceId1 = new SequenceId("key7", 800L, 4L);
        SequenceId sequenceId2 = new SequenceId("key7", 800L, 4L);
        SequenceId sequenceId3 = new SequenceId("key8", 900L, 5L);

        assertEquals(sequenceId1, sequenceId2);
        assertNotEquals(sequenceId1, sequenceId3);
        assertEquals(sequenceId1.hashCode(), sequenceId2.hashCode());
        assertNotEquals(sequenceId1.hashCode(), sequenceId3.hashCode());
    }

    @Test
    void toString_returnsNonNullString() {
        SequenceId sequenceId = new SequenceId("key9", 1000L, 6L);
        assertNotNull(sequenceId.toString());
    }
}
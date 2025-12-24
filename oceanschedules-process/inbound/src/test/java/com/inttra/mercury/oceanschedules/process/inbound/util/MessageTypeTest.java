package com.inttra.mercury.oceanschedules.process.inbound.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MessageTypeTest {

    @Test
    void testEdifactMessageType() {
        MessageType messageType = MessageType.EDIFACT;
        assertEquals("EDIFACT", messageType.getAttribute());
    }

    @Test
    void testAnsiMessageType() {
        MessageType messageType = MessageType.ANSI;
        assertEquals("X12", messageType.getAttribute());
    }

    @Test
    void testValueOf() {
        assertEquals(MessageType.EDIFACT, MessageType.valueOf("EDIFACT"));
        assertEquals(MessageType.ANSI, MessageType.valueOf("ANSI"));
    }

    @Test
    void testValues() {
        MessageType[] values = MessageType.values();
        assertEquals(2, values.length);
        assertTrue(containsType(values, MessageType.EDIFACT));
        assertTrue(containsType(values, MessageType.ANSI));
    }

    @Test
    void testEnumName() {
        assertEquals("EDIFACT", MessageType.EDIFACT.name());
        assertEquals("ANSI", MessageType.ANSI.name());
    }

    private boolean containsType(MessageType[] values, MessageType type) {
        for (MessageType value : values) {
            if (value == type) {
                return true;
            }
        }
        return false;
    }
}

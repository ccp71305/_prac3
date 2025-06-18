package com.inttra.mercury.booking.resources;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BookingResponseTest {

    @Test
    void testNoArgsConstructorAndSetters() {
        BookingResponse<String> response = new BookingResponse<>();
        response.setData("DATA");
        response.setError("ERROR");
        response.setCode("CODE");

        assertEquals("DATA", response.getData());
        assertEquals("ERROR", response.getError());
        assertEquals("CODE", response.getCode());
    }

    @Test
    void testAllArgsConstructor() {
        BookingResponse<Integer> response = new BookingResponse<>(123);
        assertEquals(123, response.getData());
        assertNull(response.getError());
        assertNull(response.getCode());
    }

    @Test
    void testSetNullValues() {
        BookingResponse<Object> response = new BookingResponse<>();
        response.setData(null);
        response.setError(null);
        response.setCode(null);

        assertNull(response.getData());
        assertNull(response.getError());
        assertNull(response.getCode());
    }

    @Test
    void testToStringEqualsAndHashCode() {
        BookingResponse<String> r1 = new BookingResponse<>("A");
        r1.setError("E");
        r1.setCode("C");

        BookingResponse<String> r2 = new BookingResponse<>("A");
        r2.setError("E");
        r2.setCode("C");

        assertEquals(r1, r2);
        assertEquals(r1.hashCode(), r2.hashCode());
        assertTrue(r1.toString().contains("A"));
        assertTrue(r1.toString().contains("E"));
        assertTrue(r1.toString().contains("C"));
    }
}
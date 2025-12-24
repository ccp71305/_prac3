package com.inttra.mercury.oceanschedules.process.inbound.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CanonicalPortTypeTest {

    @Test
    void testPlaceOfDeliveryPortType() {
        assertEquals("Place of Delivery", CanonicalPortType.PLACE_OF_DELIVERY.getAttribute());
    }

    @Test
    void testPortOfLoadPortType() {
        assertEquals("Port of Load", CanonicalPortType.PORT_OF_LOAD.getAttribute());
    }

    @Test
    void testPlaceOfReceiptPortType() {
        assertEquals("Place of Receipt", CanonicalPortType.PLACE_OF_RECEIPT.getAttribute());
    }

    @Test
    void testPortOfDischargePortType() {
        assertEquals("Port of Discharge", CanonicalPortType.PORT_OF_DISCHARGE.getAttribute());
    }

    @Test
    void testValueOf() {
        assertEquals(CanonicalPortType.PLACE_OF_DELIVERY, CanonicalPortType.valueOf("PLACE_OF_DELIVERY"));
        assertEquals(CanonicalPortType.PORT_OF_LOAD, CanonicalPortType.valueOf("PORT_OF_LOAD"));
        assertEquals(CanonicalPortType.PLACE_OF_RECEIPT, CanonicalPortType.valueOf("PLACE_OF_RECEIPT"));
        assertEquals(CanonicalPortType.PORT_OF_DISCHARGE, CanonicalPortType.valueOf("PORT_OF_DISCHARGE"));
    }

    @Test
    void testValues() {
        CanonicalPortType[] values = CanonicalPortType.values();
        assertEquals(4, values.length);
        assertTrue(containsValue(values, CanonicalPortType.PLACE_OF_DELIVERY));
        assertTrue(containsValue(values, CanonicalPortType.PORT_OF_LOAD));
        assertTrue(containsValue(values, CanonicalPortType.PLACE_OF_RECEIPT));
        assertTrue(containsValue(values, CanonicalPortType.PORT_OF_DISCHARGE));
    }

    @Test
    void testEnumName() {
        assertEquals("PLACE_OF_DELIVERY", CanonicalPortType.PLACE_OF_DELIVERY.name());
        assertEquals("PORT_OF_LOAD", CanonicalPortType.PORT_OF_LOAD.name());
        assertEquals("PLACE_OF_RECEIPT", CanonicalPortType.PLACE_OF_RECEIPT.name());
        assertEquals("PORT_OF_DISCHARGE", CanonicalPortType.PORT_OF_DISCHARGE.name());
    }

    private boolean containsValue(CanonicalPortType[] values, CanonicalPortType value) {
        for (CanonicalPortType v : values) {
            if (v == value) {
                return true;
            }
        }
        return false;
    }
}

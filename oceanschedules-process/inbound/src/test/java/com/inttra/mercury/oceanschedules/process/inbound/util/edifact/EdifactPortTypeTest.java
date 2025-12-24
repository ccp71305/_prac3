package com.inttra.mercury.oceanschedules.process.inbound.util.edifact;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EdifactPortTypeTest {

    @Test
    void testPlaceOfDeliveryGetAttribute() {
        assertEquals("7", EdifactPortType.PLACE_OF_DELIVERY.getAttribute());
    }

    @Test
    void testPortOfLoadingGetAttribute() {
        assertEquals("9", EdifactPortType.PORT_OF_LOADING.getAttribute());
    }

    @Test
    void testPlaceOfReceiptGetAttribute() {
        assertEquals("88", EdifactPortType.PLACE_OF_RECEIPT.getAttribute());
    }

    @Test
    void testPortOfDischargeGetAttribute() {
        assertEquals("11", EdifactPortType.PORT_OF_DISCHARGE.getAttribute());
    }

    @Test
    void testValueOf() {
        assertEquals(EdifactPortType.PLACE_OF_DELIVERY, EdifactPortType.valueOf("PLACE_OF_DELIVERY"));
        assertEquals(EdifactPortType.PORT_OF_LOADING, EdifactPortType.valueOf("PORT_OF_LOADING"));
        assertEquals(EdifactPortType.PLACE_OF_RECEIPT, EdifactPortType.valueOf("PLACE_OF_RECEIPT"));
        assertEquals(EdifactPortType.PORT_OF_DISCHARGE, EdifactPortType.valueOf("PORT_OF_DISCHARGE"));
    }

    @Test
    void testValues() {
        EdifactPortType[] values = EdifactPortType.values();
        assertEquals(4, values.length);
        assertTrue(containsValue(values, EdifactPortType.PLACE_OF_DELIVERY));
        assertTrue(containsValue(values, EdifactPortType.PORT_OF_LOADING));
        assertTrue(containsValue(values, EdifactPortType.PLACE_OF_RECEIPT));
        assertTrue(containsValue(values, EdifactPortType.PORT_OF_DISCHARGE));
    }

    @Test
    void testName() {
        assertEquals("PLACE_OF_DELIVERY", EdifactPortType.PLACE_OF_DELIVERY.name());
        assertEquals("PORT_OF_LOADING", EdifactPortType.PORT_OF_LOADING.name());
        assertEquals("PLACE_OF_RECEIPT", EdifactPortType.PLACE_OF_RECEIPT.name());
        assertEquals("PORT_OF_DISCHARGE", EdifactPortType.PORT_OF_DISCHARGE.name());
    }

    private boolean containsValue(EdifactPortType[] values, EdifactPortType value) {
        for (EdifactPortType v : values) {
            if (v == value) {
                return true;
            }
        }
        return false;
    }
}

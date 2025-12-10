package com.inttra.mercury.oceanschedules.client.external.evergreen;

import com.inttra.mercury.oceanschedules.persistence.portpair.model.PortPair;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class EvergreenPortPairBuilderTest {

    private EvergreenPortPairBuilder builder;

    @BeforeEach
    public void setUp() {
        builder = new EvergreenPortPairBuilder();
    }

    @Test
    public void testBuildRequestFromPortPair_ValidPortPair() {
        PortPair portPair = new PortPair();
        portPair.setLoadPortUnCode("USNYC");
        portPair.setDestinationPortUnCode("GBLON");

        Map<String, Object> result = builder.buildRequestFromPortPair(portPair);

        assertNotNull(result);
        assertEquals("USNYC", result.get("placeOfReceipt"));
        assertEquals("GBLON", result.get("placeOfDelivery"));
    }

    @Test
    public void testBuildRequestFromPortPair_WithNullValues() {
        PortPair portPair = new PortPair();
        portPair.setLoadPortUnCode(null);
        portPair.setDestinationPortUnCode(null);

        Map<String, Object> result = builder.buildRequestFromPortPair(portPair);

        assertNotNull(result);
        assertNull(result.get("placeOfReceipt"));
        assertNull(result.get("placeOfDelivery"));
    }

    @Test
    public void testGetScacs_ReturnsCorrectScacs() {
        List<String> scacs = builder.getScacs();

        assertNotNull(scacs);
        assertEquals(1, scacs.size());
        assertTrue(scacs.contains("EGLV"));
    }

    @Test
    public void testBuildJsonRequestFromPortPair_ValidPortPair() {
        PortPair portPair = new PortPair();
        portPair.setLoadPortUnCode("USNYC");
        portPair.setDestinationPortUnCode("GBLON");

        String result = builder.buildJsonRequestFromPortPair(portPair);

        assertNotNull(result);
        assertTrue(result.contains("placeOfReceipt"));
        assertTrue(result.contains("placeOfDelivery"));
        assertTrue(result.contains("USNYC"));
        assertTrue(result.contains("GBLON"));
    }

    @Test
    public void testConstants() {
        assertEquals("placeOfReceipt", EvergreenPortPairBuilder.PLACEOFRECEIPT);
        assertEquals("placeOfDelivery", EvergreenPortPairBuilder.PLACEOFDELIVERY);
    }
}

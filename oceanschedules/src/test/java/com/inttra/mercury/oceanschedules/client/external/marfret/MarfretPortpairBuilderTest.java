package com.inttra.mercury.oceanschedules.client.external.marfret;

import com.inttra.mercury.oceanschedules.persistence.portpair.model.PortPair;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class MarfretPortpairBuilderTest {

    private MarfretPortpairBuilder builder;

    @BeforeEach
    public void setUp() {
        builder = new MarfretPortpairBuilder();
    }

    @Test
    public void testBuildRequestFromPortPair_ValidPortPair() {
        PortPair portPair = new PortPair();
        portPair.setLoadPortUnCode("FRMRS");
        portPair.setDestinationPortUnCode("USNYC");

        Map<String, Object> result = builder.buildRequestFromPortPair(portPair);

        assertNotNull(result);
        assertEquals("FRMRS", result.get("originPort"));
        assertEquals("USNYC", result.get("destinationPort"));
    }

    @Test
    public void testBuildRequestFromPortPair_WithNullValues() {
        PortPair portPair = new PortPair();
        portPair.setLoadPortUnCode(null);
        portPair.setDestinationPortUnCode(null);

        Map<String, Object> result = builder.buildRequestFromPortPair(portPair);

        assertNotNull(result);
        assertNull(result.get("originPort"));
        assertNull(result.get("destinationPort"));
    }

    @Test
    public void testGetScacs_ReturnsCorrectScacs() {
        List<String> scacs = builder.getScacs();

        assertNotNull(scacs);
        assertEquals(1, scacs.size());
        assertTrue(scacs.contains("MFUS"));
    }

    @Test
    public void testBuildJsonRequestFromPortPair_ValidPortPair() {
        PortPair portPair = new PortPair();
        portPair.setLoadPortUnCode("FRMRS");
        portPair.setDestinationPortUnCode("USNYC");

        String result = builder.buildJsonRequestFromPortPair(portPair);

        assertNotNull(result);
        assertTrue(result.contains("originPort"));
        assertTrue(result.contains("destinationPort"));
        assertTrue(result.contains("FRMRS"));
        assertTrue(result.contains("USNYC"));
    }
}

package com.inttra.mercury.oceanschedules.client.external.zim;

import com.inttra.mercury.oceanschedules.persistence.portpair.model.PortPair;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ZimPortpairBuilderTest {

    private ZimPortpairBuilder builder;

    @BeforeEach
    public void setUp() {
        builder = new ZimPortpairBuilder();
    }

    @Test
    public void testBuildRequestFromPortPair_ValidPortPair() {
        PortPair portPair = new PortPair();
        portPair.setLoadPortUnCode("ILHFA");
        portPair.setDestinationPortUnCode("USNYC");

        Map<String, Object> result = builder.buildRequestFromPortPair(portPair);

        assertNotNull(result);
        assertEquals("ILHFA", result.get("originCode"));
        assertEquals("USNYC", result.get("destCode"));
    }

    @Test
    public void testBuildRequestFromPortPair_WithNullValues() {
        PortPair portPair = new PortPair();
        portPair.setLoadPortUnCode(null);
        portPair.setDestinationPortUnCode(null);

        Map<String, Object> result = builder.buildRequestFromPortPair(portPair);

        assertNotNull(result);
        assertNull(result.get("originCode"));
        assertNull(result.get("destCode"));
    }

    @Test
    public void testGetScacs_ReturnsCorrectScacs() {
        List<String> scacs = builder.getScacs();

        assertNotNull(scacs);
        assertEquals(1, scacs.size());
        assertTrue(scacs.contains("ZIMU"));
    }

    @Test
    public void testBuildJsonRequestFromPortPair_ValidPortPair() {
        PortPair portPair = new PortPair();
        portPair.setLoadPortUnCode("ILHFA");
        portPair.setDestinationPortUnCode("USNYC");

        String result = builder.buildJsonRequestFromPortPair(portPair);

        assertNotNull(result);
        assertTrue(result.contains("originCode"));
        assertTrue(result.contains("destCode"));
        assertTrue(result.contains("ILHFA"));
        assertTrue(result.contains("USNYC"));
    }
}

package com.inttra.mercury.oceanschedules.client.external.neptune;

import com.inttra.mercury.oceanschedules.persistence.portpair.model.PortPair;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class NeptunePortpairBuilderTest {

    private NeptunePortpairBuilder builder;

    @BeforeEach
    public void setUp() {
        builder = new NeptunePortpairBuilder();
    }

    @Test
    public void testBuildRequestFromPortPair_ValidPortPair() {
        PortPair portPair = new PortPair();
        portPair.setLoadPortUnCode("USNYC");
        portPair.setDestinationPortUnCode("GBLON");

        Map<String, Object> result = builder.buildRequestFromPortPair(portPair);

        assertNotNull(result);
        assertTrue(result.containsKey("neptune"));
        
        Object neptuneRequest = result.get("neptune");
        assertNotNull(neptuneRequest);
    }

    @Test
    public void testBuildRequestFromPortPair_WithNullValues() {
        PortPair portPair = new PortPair();
        portPair.setLoadPortUnCode(null);
        portPair.setDestinationPortUnCode(null);

        Map<String, Object> result = builder.buildRequestFromPortPair(portPair);

        assertNotNull(result);
        assertTrue(result.containsKey("neptune"));
    }

    @Test
    public void testGetScacs_ReturnsCorrectScacs() {
        List<String> scacs = builder.getScacs();

        assertNotNull(scacs);
        assertEquals(1, scacs.size());
        assertTrue(scacs.contains("NPDT"));
    }

    @Test
    public void testBuildJsonRequestFromPortPair_ValidPortPair() {
        PortPair portPair = new PortPair();
        portPair.setLoadPortUnCode("USNYC");
        portPair.setDestinationPortUnCode("GBLON");

        String result = builder.buildJsonRequestFromPortPair(portPair);

        assertNotNull(result);
        assertTrue(result.contains("values"));
        assertTrue(result.contains("mode"));
        assertTrue(result.contains("origin"));
        assertTrue(result.contains("delivery"));
        assertTrue(result.contains("portpair"));
        assertTrue(result.contains("USNYC"));
        assertTrue(result.contains("GBLON"));
    }

    @Test
    public void testConstants() {
        assertEquals("neptune", NeptunePortpairBuilder.NEPTUNE);
    }
}

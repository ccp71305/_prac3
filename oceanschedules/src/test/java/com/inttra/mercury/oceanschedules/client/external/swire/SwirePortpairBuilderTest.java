package com.inttra.mercury.oceanschedules.client.external.swire;

import com.inttra.mercury.oceanschedules.persistence.portpair.model.PortPair;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class SwirePortpairBuilderTest {

    private SwirePortpairBuilder builder;

    @BeforeEach
    public void setUp() {
        builder = new SwirePortpairBuilder();
    }

    @Test
    public void testBuildRequestFromPortPair_ValidPortPair() {
        PortPair portPair = new PortPair();
        portPair.setLoadPortUnCode("HKHKG");
        portPair.setDestinationPortUnCode("USNYC");

        Map<String, Object> result = builder.buildRequestFromPortPair(portPair);

        assertNotNull(result);
        assertTrue(result.containsKey("swire"));
        
        Object swireRequest = result.get("swire");
        assertNotNull(swireRequest);
    }

    @Test
    public void testBuildRequestFromPortPair_WithNullValues() {
        PortPair portPair = new PortPair();
        portPair.setLoadPortUnCode(null);
        portPair.setDestinationPortUnCode(null);

        Map<String, Object> result = builder.buildRequestFromPortPair(portPair);

        assertNotNull(result);
        assertTrue(result.containsKey("swire"));
    }

    @Test
    public void testGetScacs_ReturnsCorrectScacs() {
        List<String> scacs = builder.getScacs();

        assertNotNull(scacs);
        assertEquals(1, scacs.size());
        assertTrue(scacs.contains("CHVW"));
    }

    @Test
    public void testBuildJsonRequestFromPortPair_ValidPortPair() {
        PortPair portPair = new PortPair();
        portPair.setLoadPortUnCode("HKHKG");
        portPair.setDestinationPortUnCode("USNYC");

        String result = builder.buildJsonRequestFromPortPair(portPair);

        assertNotNull(result);
        assertTrue(result.contains("values"));
        assertTrue(result.contains("mode"));
        assertTrue(result.contains("origin"));
        assertTrue(result.contains("delivery"));
        assertTrue(result.contains("portpair"));
        assertTrue(result.contains("HKHKG"));
        assertTrue(result.contains("USNYC"));
    }
}

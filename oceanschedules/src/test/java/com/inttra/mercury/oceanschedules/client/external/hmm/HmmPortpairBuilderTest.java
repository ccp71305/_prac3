package com.inttra.mercury.oceanschedules.client.external.hmm;

import com.inttra.mercury.oceanschedules.persistence.portpair.model.PortPair;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class HmmPortpairBuilderTest {

    private HmmPortpairBuilder builder;

    @BeforeEach
    public void setUp() {
        builder = new HmmPortpairBuilder();
    }

    @Test
    public void testBuildRequestFromPortPair_ValidPortPair() {
        PortPair portPair = new PortPair();
        portPair.setLoadPortUnCode("KRPUS");
        portPair.setDestinationPortUnCode("USNYC");

        Map<String, Object> result = builder.buildRequestFromPortPair(portPair);

        assertNotNull(result);
        assertTrue(result.containsKey("hmm"));
        
        Object hmmRequest = result.get("hmm");
        assertNotNull(hmmRequest);
    }

    @Test
    public void testBuildRequestFromPortPair_WithNullValues() {
        PortPair portPair = new PortPair();
        portPair.setLoadPortUnCode(null);
        portPair.setDestinationPortUnCode(null);

        Map<String, Object> result = builder.buildRequestFromPortPair(portPair);

        assertNotNull(result);
        assertTrue(result.containsKey("hmm"));
    }

    @Test
    public void testGetScacs_ReturnsCorrectScacs() {
        List<String> scacs = builder.getScacs();

        assertNotNull(scacs);
        assertEquals(1, scacs.size());
        assertTrue(scacs.contains("HDMU"));
    }

    @Test
    public void testBuildJsonRequestFromPortPair_ValidPortPair() {
        PortPair portPair = new PortPair();
        portPair.setLoadPortUnCode("KRPUS");
        portPair.setDestinationPortUnCode("USNYC");

        String result = builder.buildJsonRequestFromPortPair(portPair);

        assertNotNull(result);
        assertTrue(result.contains("fromLocationCode"));
        assertTrue(result.contains("toLocationCode"));
        assertTrue(result.contains("receiveTermCode"));
        assertTrue(result.contains("deliveryTermCode"));
        assertTrue(result.contains("KRPUS"));
        assertTrue(result.contains("USNYC"));
        assertTrue(result.contains("CY"));
    }

    @Test
    public void testConstants() {
        assertEquals("hmm", HmmPortpairBuilder.HMM);
    }
}

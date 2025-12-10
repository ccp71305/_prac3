package com.inttra.mercury.oceanschedules.client.external.sealead;

import com.inttra.mercury.oceanschedules.persistence.portpair.model.PortPair;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class SeaLeadPortpairBuilderTest {

    private SeaLeadPortpairBuilder builder;

    @BeforeEach
    public void setUp() {
        builder = new SeaLeadPortpairBuilder();
    }

    @Test
    public void testBuildRequestFromPortPair_ValidPortPair() {
        PortPair portPair = new PortPair();
        portPair.setLoadPortUnCode("JPYOK");
        portPair.setDestinationPortUnCode("USNYC");

        Map<String, Object> result = builder.buildRequestFromPortPair(portPair);

        assertNotNull(result);
        assertTrue(result.containsKey("$filter"));
        
        Object filter = result.get("$filter");
        assertNotNull(filter);
        String filterStr = filter.toString();
        assertTrue(filterStr.contains("Originunloc eq 'JPYOK'"));
        assertTrue(filterStr.contains("Destinationunloc eq 'USNYC'"));
    }

    @Test
    public void testBuildRequestFromPortPair_WithNullValues() {
        PortPair portPair = new PortPair();
        portPair.setLoadPortUnCode(null);
        portPair.setDestinationPortUnCode(null);

        Map<String, Object> result = builder.buildRequestFromPortPair(portPair);

        assertNotNull(result);
        assertTrue(result.containsKey("$filter"));
        
        Object filter = result.get("$filter");
        assertNotNull(filter);
        String filterStr = filter.toString();
        assertTrue(filterStr.contains("Originunloc eq 'null'"));
        assertTrue(filterStr.contains("Destinationunloc eq 'null'"));
    }

    @Test
    public void testGetScacs_ReturnsCorrectScacs() {
        List<String> scacs = builder.getScacs();

        assertNotNull(scacs);
        assertEquals(1, scacs.size());
        assertTrue(scacs.contains("SJHH"));
    }

    @Test
    public void testBuildJsonRequestFromPortPair_ValidPortPair() {
        PortPair portPair = new PortPair();
        portPair.setLoadPortUnCode("JPYOK");
        portPair.setDestinationPortUnCode("USNYC");

        String result = builder.buildJsonRequestFromPortPair(portPair);

        assertNotNull(result);
        assertTrue(result.contains("$filter"));
        assertTrue(result.contains("Originunloc"));
        assertTrue(result.contains("Destinationunloc"));
    }

    @Test
    public void testConstants() {
        assertEquals("$filter", SeaLeadPortpairBuilder.SEALEAD_FILTER);
    }
}

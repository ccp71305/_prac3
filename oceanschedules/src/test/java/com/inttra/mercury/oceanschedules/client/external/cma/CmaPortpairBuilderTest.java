package com.inttra.mercury.oceanschedules.client.external.cma;

import com.inttra.mercury.oceanschedules.persistence.portpair.model.PortPair;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class CmaPortpairBuilderTest {

    private CmaPortpairBuilder builder;

    @BeforeEach
    public void setUp() {
        builder = new CmaPortpairBuilder();
    }

    @Test
    public void testBuildRequestFromPortPair_ValidPortPair() {
        PortPair portPair = new PortPair();
        portPair.setLoadPortUnCode("USNYC");
        portPair.setDestinationPortUnCode("GBLON");

        Map<String, Object> result = builder.buildRequestFromPortPair(portPair);

        assertNotNull(result);
        assertEquals("USNYC", result.get("unLocodePlaceOfLoading"));
        assertEquals("GBLON", result.get("unLocodePlaceOfDischarge"));
    }

    @Test
    public void testBuildRequestFromPortPair_WithNullValues() {
        PortPair portPair = new PortPair();
        portPair.setLoadPortUnCode(null);
        portPair.setDestinationPortUnCode(null);

        Map<String, Object> result = builder.buildRequestFromPortPair(portPair);

        assertNotNull(result);
        assertNull(result.get("unLocodePlaceOfLoading"));
        assertNull(result.get("unLocodePlaceOfDischarge"));
    }

    @Test
    public void testGetScacs_ReturnsCorrectScacs() {
        List<String> scacs = builder.getScacs();

        assertNotNull(scacs);
        assertEquals(4, scacs.size());
        assertTrue(scacs.contains("CMDU"));
        assertTrue(scacs.contains("ANNU"));
        assertTrue(scacs.contains("CHNL"));
        assertTrue(scacs.contains("APLU"));
    }

    @Test
    public void testBuildJsonRequestFromPortPair_ValidPortPair() {
        PortPair portPair = new PortPair();
        portPair.setLoadPortUnCode("USNYC");
        portPair.setDestinationPortUnCode("GBLON");

        String result = builder.buildJsonRequestFromPortPair(portPair);

        assertNotNull(result);
        assertTrue(result.contains("unLocodePlaceOfLoading"));
        assertTrue(result.contains("unLocodePlaceOfDischarge"));
        assertTrue(result.contains("USNYC"));
        assertTrue(result.contains("GBLON"));
    }

    @Test
    public void testBuildJsonRequestFromPortPair_WithEmptyValues() {
        PortPair portPair = new PortPair();
        portPair.setLoadPortUnCode("");
        portPair.setDestinationPortUnCode("");

        String result = builder.buildJsonRequestFromPortPair(portPair);

        assertNotNull(result);
        assertTrue(result.contains("unLocodePlaceOfLoading"));
        assertTrue(result.contains("unLocodePlaceOfDischarge"));
    }
}

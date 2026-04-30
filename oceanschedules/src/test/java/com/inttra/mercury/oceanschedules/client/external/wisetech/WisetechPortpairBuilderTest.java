package com.inttra.mercury.oceanschedules.client.external.wisetech;

import com.inttra.mercury.oceanschedules.persistence.portpair.model.PortPair;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class WisetechPortpairBuilderTest {

    private WisetechPortpairBuilder builder;

    @BeforeEach
    public void setUp() {
        builder = new WisetechPortpairBuilder();
    }

    @Test
    public void testBuildRequestFromPortPair_ValidPortPair() {
        PortPair portPair = new PortPair();
        portPair.setLoadPortUnCode("CNSHA");
        portPair.setDestinationPortUnCode("USNYC");

        Map<String, Object> result = builder.buildRequestFromPortPair(portPair);

        assertNotNull(result);
        assertEquals("CNSHA", result.get("LoadPort"));
        assertEquals("USNYC", result.get("DischargePort"));
    }

    @Test
    public void testBuildRequestFromPortPair_WithNullValues() {
        PortPair portPair = new PortPair();
        portPair.setLoadPortUnCode(null);
        portPair.setDestinationPortUnCode(null);

        Map<String, Object> result = builder.buildRequestFromPortPair(portPair);

        assertNotNull(result);
        assertNull(result.get("LoadPort"));
        assertNull(result.get("DischargePort"));
    }

    @Test
    public void testGetScacs_ReturnsCorrectScacs() {
        List<String> scacs = builder.getScacs();

        assertNotNull(scacs);
        assertEquals(15, scacs.size());
        assertTrue(scacs.contains("OOLU"));
        assertTrue(scacs.contains("ECUW"));
        assertTrue(scacs.contains("WAIC"));
        assertTrue(scacs.contains("NAQA"));
        assertTrue(scacs.contains("WECC"));
        assertTrue(scacs.contains("NCLU"));
        assertTrue(scacs.contains("SMLM"));
        assertTrue(scacs.contains("LMCU"));
        assertTrue(scacs.contains("BGFU"));
        assertTrue(scacs.contains("GETU"));
        assertTrue(scacs.contains("TRBR"));
        assertTrue(scacs.contains("SLSD"));
        assertTrue(scacs.contains("SMLU"));
        assertTrue(scacs.contains("SBLF"));
        assertTrue(scacs.contains("MAEU"));
    }

    @Test
    public void testGetScacs_ContainsMigratedMaeu() {
        List<String> scacs = builder.getScacs();

        assertNotNull(scacs);
        assertTrue(scacs.contains("MAEU"),
                "MAEU should be included as a supported carrier SCAC after migration from Maersk to WiseTech collector");
    }

    @Test
    public void testBuildRequestFromPortPair_ForMaeu() {
        PortPair portPair = new PortPair();
        portPair.setScac("MAEU");
        portPair.setLoadPortUnCode("AEAUH");
        portPair.setDestinationPortUnCode("AEJEA");

        Map<String, Object> result = builder.buildRequestFromPortPair(portPair);

        assertNotNull(result);
        assertEquals("AEAUH", result.get("LoadPort"));
        assertEquals("AEJEA", result.get("DischargePort"));
        assertEquals(2, result.size(),
                "MAEU port pair payload must contain only LoadPort and DischargePort in WiseTech format");
    }

    @Test
    public void testBuildJsonRequestFromPortPair_ForMaeu_ProducesWiseTechFormat() {
        PortPair portPair = new PortPair();
        portPair.setScac("MAEU");
        portPair.setLoadPortUnCode("ADALV");
        portPair.setDestinationPortUnCode("USLAX");

        String result = builder.buildJsonRequestFromPortPair(portPair);

        assertNotNull(result);
        assertTrue(result.contains("\"LoadPort\":\"ADALV\""));
        assertTrue(result.contains("\"DischargePort\":\"USLAX\""));
    }

    @Test
    public void testGetScacs_ContainsNewlyAddedSmlu() {
        List<String> scacs = builder.getScacs();

        assertNotNull(scacs);
        assertTrue(scacs.contains("SMLU"), "SMLU should be included as a supported carrier SCAC");
    }

    @Test
    public void testGetScacs_ContainsNewlyAddedSblf() {
        List<String> scacs = builder.getScacs();

        assertNotNull(scacs);
        assertTrue(scacs.contains("SBLF"), "SBLF should be included as a supported carrier SCAC");
    }

    @Test
    public void testGetScacs_IsImmutable() {
        List<String> scacs = builder.getScacs();

        assertNotNull(scacs);
        assertThrows(UnsupportedOperationException.class, () -> scacs.add("TEST"));
    }

    @Test
    public void testBuildRequestFromPortPair_MapKeysAreCorrect() {
        PortPair portPair = new PortPair();
        portPair.setLoadPortUnCode("SGSIN");
        portPair.setDestinationPortUnCode("DEHAM");

        Map<String, Object> result = builder.buildRequestFromPortPair(portPair);

        assertNotNull(result);
        assertTrue(result.containsKey("LoadPort"), "Request map must contain 'LoadPort' key");
        assertTrue(result.containsKey("DischargePort"), "Request map must contain 'DischargePort' key");
        assertEquals(2, result.size(), "Request map must contain exactly 2 keys");
    }

    @Test
    public void testBuildJsonRequestFromPortPair_ValidPortPair() {
        PortPair portPair = new PortPair();
        portPair.setLoadPortUnCode("CNSHA");
        portPair.setDestinationPortUnCode("USNYC");

        String result = builder.buildJsonRequestFromPortPair(portPair);

        assertNotNull(result);
        assertTrue(result.contains("LoadPort"));
        assertTrue(result.contains("DischargePort"));
        assertTrue(result.contains("CNSHA"));
        assertTrue(result.contains("USNYC"));
    }
}

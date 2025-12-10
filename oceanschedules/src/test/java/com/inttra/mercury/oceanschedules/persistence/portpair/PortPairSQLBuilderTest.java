package com.inttra.mercury.oceanschedules.persistence.portpair;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PortPairSQLBuilderTest {

    private PortPairSQLBuilder portPairSQLBuilder;

    @BeforeEach
    void setUp() {
        portPairSQLBuilder = new PortPairSQLBuilder();
    }

    @Test
    void testBuildPortPairSearchQuery_WithAllParameters() {
        String scac = "MAEU";
        String loadPort = "USLAX";
        String destPort = "CNSHA";
        Boolean supported = true;

        String query = portPairSQLBuilder.buildPortPairSearchQuery(scac, loadPort, destPort, supported);

        assertNotNull(query);
        assertTrue(query.contains("SELECT"));
        assertTrue(query.contains("FROM OceanSchedules.CarrierPortPair pp"));
        assertTrue(query.contains("pp.scac = #{scac}"));
        assertTrue(query.contains("pp.loadPortUnCode = #{loadPortUnCode}"));
        assertTrue(query.contains("pp.destinationPortUnCode = #{destinationPortUnCode}"));
        assertTrue(query.contains("pp.supportedByCarrier = #{supportedByCarrier}"));
        assertTrue(query.contains("WHERE"));
    }

    @Test
    void testBuildPortPairSearchQuery_WithScacOnly() {
        String scac = "MAEU";

        String query = portPairSQLBuilder.buildPortPairSearchQuery(scac, null, null, null);

        assertNotNull(query);
        assertTrue(query.contains("SELECT"));
        assertTrue(query.contains("FROM OceanSchedules.CarrierPortPair pp"));
        assertTrue(query.contains("pp.scac = #{scac}"));
        assertFalse(query.contains("pp.loadPortUnCode"));
        assertFalse(query.contains("pp.destinationPortUnCode"));
        assertFalse(query.contains("pp.supportedByCarrier"));
    }

    @Test
    void testBuildPortPairSearchQuery_WithLoadPortOnly() {
        String loadPort = "USLAX";

        String query = portPairSQLBuilder.buildPortPairSearchQuery(null, loadPort, null, null);

        assertNotNull(query);
        assertTrue(query.contains("SELECT"));
        assertTrue(query.contains("FROM OceanSchedules.CarrierPortPair pp"));
        assertTrue(query.contains("pp.loadPortUnCode = #{loadPortUnCode}"));
        assertFalse(query.contains("pp.scac = #{scac}"));
        assertFalse(query.contains("pp.destinationPortUnCode"));
        assertFalse(query.contains("pp.supportedByCarrier"));
    }

    @Test
    void testBuildPortPairSearchQuery_WithDestinationPortOnly() {
        String destPort = "CNSHA";

        String query = portPairSQLBuilder.buildPortPairSearchQuery(null, null, destPort, null);

        assertNotNull(query);
        assertTrue(query.contains("SELECT"));
        assertTrue(query.contains("FROM OceanSchedules.CarrierPortPair pp"));
        assertTrue(query.contains("pp.destinationPortUnCode = #{destinationPortUnCode}"));
        assertFalse(query.contains("pp.scac = #{scac}"));
        assertFalse(query.contains("pp.loadPortUnCode"));
        assertFalse(query.contains("pp.supportedByCarrier"));
    }

    @Test
    void testBuildPortPairSearchQuery_WithSupportedByCarrierOnly() {
        Boolean supported = true;

        String query = portPairSQLBuilder.buildPortPairSearchQuery(null, null, null, supported);

        assertNotNull(query);
        assertTrue(query.contains("SELECT"));
        assertTrue(query.contains("FROM OceanSchedules.CarrierPortPair pp"));
        assertTrue(query.contains("pp.supportedByCarrier = #{supportedByCarrier}"));
        assertFalse(query.contains("pp.scac = #{scac}"));
        assertFalse(query.contains("pp.loadPortUnCode"));
        assertFalse(query.contains("pp.destinationPortUnCode"));
    }

    @Test
    void testBuildPortPairSearchQuery_WithSupportedByCarrierFalse() {
        Boolean supported = false;

        String query = portPairSQLBuilder.buildPortPairSearchQuery(null, null, null, supported);

        assertNotNull(query);
        assertTrue(query.contains("SELECT"));
        assertTrue(query.contains("FROM OceanSchedules.CarrierPortPair pp"));
        assertTrue(query.contains("pp.supportedByCarrier = #{supportedByCarrier}"));
    }

    @Test
    void testBuildPortPairSearchQuery_WithNoParameters() {
        String query = portPairSQLBuilder.buildPortPairSearchQuery(null, null, null, null);

        assertNotNull(query);
        assertTrue(query.contains("SELECT"));
        assertTrue(query.contains("FROM OceanSchedules.CarrierPortPair pp"));
        assertFalse(query.contains("WHERE"));
        assertFalse(query.contains("pp.scac"));
        assertFalse(query.contains("pp.loadPortUnCode"));
        assertFalse(query.contains("pp.destinationPortUnCode"));
        assertFalse(query.contains("pp.supportedByCarrier"));
    }

    @Test
    void testBuildPortPairSearchQuery_WithEmptyStrings() {
        String query = portPairSQLBuilder.buildPortPairSearchQuery("", "", "", null);

        assertNotNull(query);
        assertTrue(query.contains("SELECT"));
        assertTrue(query.contains("FROM OceanSchedules.CarrierPortPair pp"));
        assertFalse(query.contains("WHERE"));
        assertFalse(query.contains("pp.scac"));
        assertFalse(query.contains("pp.loadPortUnCode"));
        assertFalse(query.contains("pp.destinationPortUnCode"));
    }

    @Test
    void testBuildPortPairSearchQuery_WithBlankStrings() {
        String query = portPairSQLBuilder.buildPortPairSearchQuery("   ", "   ", "   ", null);

        assertNotNull(query);
        assertTrue(query.contains("SELECT"));
        assertTrue(query.contains("FROM OceanSchedules.CarrierPortPair pp"));
        assertFalse(query.contains("WHERE"));
        assertFalse(query.contains("pp.scac"));
        assertFalse(query.contains("pp.loadPortUnCode"));
        assertFalse(query.contains("pp.destinationPortUnCode"));
    }

    @Test
    void testBuildPortPairSearchQuery_WithScacAndLoadPort() {
        String scac = "MAEU";
        String loadPort = "USLAX";

        String query = portPairSQLBuilder.buildPortPairSearchQuery(scac, loadPort, null, null);

        assertNotNull(query);
        assertTrue(query.contains("SELECT"));
        assertTrue(query.contains("FROM OceanSchedules.CarrierPortPair pp"));
        assertTrue(query.contains("pp.scac = #{scac}"));
        assertTrue(query.contains("pp.loadPortUnCode = #{loadPortUnCode}"));
        assertFalse(query.contains("pp.destinationPortUnCode"));
        assertFalse(query.contains("pp.supportedByCarrier"));
    }

    @Test
    void testBuildPortPairSearchQuery_WithScacAndDestinationPort() {
        String scac = "HLCU";
        String destPort = "CNSHA";

        String query = portPairSQLBuilder.buildPortPairSearchQuery(scac, null, destPort, null);

        assertNotNull(query);
        assertTrue(query.contains("SELECT"));
        assertTrue(query.contains("FROM OceanSchedules.CarrierPortPair pp"));
        assertTrue(query.contains("pp.scac = #{scac}"));
        assertTrue(query.contains("pp.destinationPortUnCode = #{destinationPortUnCode}"));
        assertFalse(query.contains("pp.loadPortUnCode"));
        assertFalse(query.contains("pp.supportedByCarrier"));
    }

    @Test
    void testBuildPortPairSearchQuery_WithLoadAndDestinationPorts() {
        String loadPort = "USLAX";
        String destPort = "CNSHA";

        String query = portPairSQLBuilder.buildPortPairSearchQuery(null, loadPort, destPort, null);

        assertNotNull(query);
        assertTrue(query.contains("SELECT"));
        assertTrue(query.contains("FROM OceanSchedules.CarrierPortPair pp"));
        assertTrue(query.contains("pp.loadPortUnCode = #{loadPortUnCode}"));
        assertTrue(query.contains("pp.destinationPortUnCode = #{destinationPortUnCode}"));
        assertFalse(query.contains("pp.scac = #{scac}"));
        assertFalse(query.contains("pp.supportedByCarrier"));
    }

    @Test
    void testBuildPortPairSearchQuery_ContainsAllSelectColumns() {
        String query = portPairSQLBuilder.buildPortPairSearchQuery("MAEU", "USLAX", "CNSHA", true);

        assertNotNull(query);
        assertTrue(query.contains("id"));
        assertTrue(query.contains("scac"));
        assertTrue(query.contains("loadPortUnCode"));
        assertTrue(query.contains("destinationPortUnCode"));
        assertTrue(query.contains("supportedByCarrier"));
        assertTrue(query.contains("createdDate"));
        assertTrue(query.contains("createdBy"));
        assertTrue(query.contains("lastModifiedDate"));
        assertTrue(query.contains("lastModifiedBy"));
        assertTrue(query.contains("requestPayload"));
        assertTrue(query.contains("processDate"));
        assertTrue(query.contains("processStatus"));
        assertTrue(query.contains("errorMessage"));
    }

    @Test
    void testBuildPortPairSearchQuery_WithScacAndSupported() {
        String scac = "MAEU";
        Boolean supported = true;

        String query = portPairSQLBuilder.buildPortPairSearchQuery(scac, null, null, supported);

        assertNotNull(query);
        assertTrue(query.contains("pp.scac = #{scac}"));
        assertTrue(query.contains("pp.supportedByCarrier = #{supportedByCarrier}"));
        assertTrue(query.contains("WHERE"));
    }

    @Test
    void testBuildPortPairSearchQuery_WithThreeParameters() {
        String scac = "MAEU";
        String loadPort = "USLAX";
        Boolean supported = false;

        String query = portPairSQLBuilder.buildPortPairSearchQuery(scac, loadPort, null, supported);

        assertNotNull(query);
        assertTrue(query.contains("pp.scac = #{scac}"));
        assertTrue(query.contains("pp.loadPortUnCode = #{loadPortUnCode}"));
        assertTrue(query.contains("pp.supportedByCarrier = #{supportedByCarrier}"));
        assertFalse(query.contains("pp.destinationPortUnCode"));
    }
}

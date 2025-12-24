package com.inttra.mercury.oceanschedules.process.inbound.util.edifact;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EdifactQualifierTest {

    @Test
    void testNadCodeQualifierGetAttribute() {
        assertEquals("CA", EdifactQualifier.NAD_CODE_QUALIFIER.getAttribute());
    }

    @Test
    void testNadIdentificationCodeGetAttribute() {
        assertEquals("160", EdifactQualifier.NAD_IDENTIFICATION_CODE.getAttribute());
    }

    @Test
    void testNadResponsibleAgencyCodeGetAttribute() {
        assertEquals("87", EdifactQualifier.NAD_RESPONSIBLE_AGENCY_CODE.getAttribute());
    }

    @Test
    void testLocResponsibleAgencyCodeGetAttribute() {
        assertEquals("6", EdifactQualifier.LOC_RESPONSIBLE_AGENCY_CODE.getAttribute());
    }

    @Test
    void testLloydsResponsibleAgencyCodeGetAttribute() {
        assertEquals("11", EdifactQualifier.LLOYDS_RESPONSIBLE_AGENCY_CODE.getAttribute());
    }

    @Test
    void testValueOf() {
        assertEquals(EdifactQualifier.NAD_CODE_QUALIFIER, EdifactQualifier.valueOf("NAD_CODE_QUALIFIER"));
        assertEquals(EdifactQualifier.NAD_IDENTIFICATION_CODE, EdifactQualifier.valueOf("NAD_IDENTIFICATION_CODE"));
        assertEquals(EdifactQualifier.NAD_RESPONSIBLE_AGENCY_CODE, EdifactQualifier.valueOf("NAD_RESPONSIBLE_AGENCY_CODE"));
        assertEquals(EdifactQualifier.LOC_RESPONSIBLE_AGENCY_CODE, EdifactQualifier.valueOf("LOC_RESPONSIBLE_AGENCY_CODE"));
        assertEquals(EdifactQualifier.LLOYDS_RESPONSIBLE_AGENCY_CODE, EdifactQualifier.valueOf("LLOYDS_RESPONSIBLE_AGENCY_CODE"));
    }

    @Test
    void testValues() {
        EdifactQualifier[] values = EdifactQualifier.values();
        assertEquals(5, values.length);
        assertTrue(containsValue(values, EdifactQualifier.NAD_CODE_QUALIFIER));
        assertTrue(containsValue(values, EdifactQualifier.NAD_IDENTIFICATION_CODE));
        assertTrue(containsValue(values, EdifactQualifier.NAD_RESPONSIBLE_AGENCY_CODE));
        assertTrue(containsValue(values, EdifactQualifier.LOC_RESPONSIBLE_AGENCY_CODE));
        assertTrue(containsValue(values, EdifactQualifier.LLOYDS_RESPONSIBLE_AGENCY_CODE));
    }

    @Test
    void testName() {
        assertEquals("NAD_CODE_QUALIFIER", EdifactQualifier.NAD_CODE_QUALIFIER.name());
        assertEquals("NAD_IDENTIFICATION_CODE", EdifactQualifier.NAD_IDENTIFICATION_CODE.name());
        assertEquals("NAD_RESPONSIBLE_AGENCY_CODE", EdifactQualifier.NAD_RESPONSIBLE_AGENCY_CODE.name());
        assertEquals("LOC_RESPONSIBLE_AGENCY_CODE", EdifactQualifier.LOC_RESPONSIBLE_AGENCY_CODE.name());
        assertEquals("LLOYDS_RESPONSIBLE_AGENCY_CODE", EdifactQualifier.LLOYDS_RESPONSIBLE_AGENCY_CODE.name());
    }

    private boolean containsValue(EdifactQualifier[] values, EdifactQualifier value) {
        for (EdifactQualifier v : values) {
            if (v == value) {
                return true;
            }
        }
        return false;
    }
}

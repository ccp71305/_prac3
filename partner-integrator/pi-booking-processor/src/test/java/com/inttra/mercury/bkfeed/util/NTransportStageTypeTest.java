package com.inttra.mercury.bkfeed.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.inttra.mercury.common.exception.EException;

class NTransportStageTypeTest {

    @Test
    void testEnumValues() {
        NTransportStageType[] values = NTransportStageType.values();
        assertEquals(3, values.length);
        
        assertEquals(NTransportStageType.MainCarriage, values[0]);
        assertEquals(NTransportStageType.OnCarriage, values[1]);
        assertEquals(NTransportStageType.PreCarriage, values[2]);
    }

    @Test
    void testGetCode() {
        assertEquals(2, NTransportStageType.MainCarriage.getCode());
        assertEquals(3, NTransportStageType.OnCarriage.getCode());
        assertEquals(1, NTransportStageType.PreCarriage.getCode());
    }

    @Test
    void testGetName() {
        assertEquals("MainCarriage", NTransportStageType.MainCarriage.getName());
        assertEquals("OnCarriage", NTransportStageType.OnCarriage.getName());
        assertEquals("PreCarriage", NTransportStageType.PreCarriage.getName());
    }

    @Test
    void testResolveWithValidCode() {
        assertEquals(NTransportStageType.MainCarriage, NTransportStageType.resolve(2));
        assertEquals(NTransportStageType.OnCarriage, NTransportStageType.resolve(3));
        assertEquals(NTransportStageType.PreCarriage, NTransportStageType.resolve(1));
    }

    @Test
    void testResolveWithNullCode() {
        assertNull(NTransportStageType.resolve((Integer) null));
    }

    @Test
    void testResolveWithInvalidCode() {
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            NTransportStageType.resolve(999);
        });
        assertTrue(exception.getMessage().contains("NTransportStageType : Invalid Code:999"));
    }

    @Test
    void testResolveByNameWithValidName() throws EException {
        assertEquals(NTransportStageType.MainCarriage, NTransportStageType.resolve("MainCarriage"));
        assertEquals(NTransportStageType.OnCarriage, NTransportStageType.resolve("OnCarriage"));
        assertEquals(NTransportStageType.PreCarriage, NTransportStageType.resolve("PreCarriage"));
    }

    @Test
    void testResolveByNameWithNullName() throws EException {
        assertNull(NTransportStageType.resolve((String) null));
    }

    @Test
    void testResolveByNameWithInvalidName() {
        EException exception = assertThrows(EException.class, () -> {
            NTransportStageType.resolve("InvalidName");
        });
        assertTrue(exception.getMessage().contains("Unable to resolve NTransportStageType InvalidName"));
    }

    @Test
    void testGetDescriptionReturnsNull() {
        // Since setDescription is private and never called, description should be null
        assertNull(NTransportStageType.MainCarriage.getDescription());
        assertNull(NTransportStageType.OnCarriage.getDescription());
        assertNull(NTransportStageType.PreCarriage.getDescription());
    }

    @Test
    void testGetEdifactCodeReturnsNull() {
        // Since setEdifactCode is private and never called, edifactCode should be null
        assertNull(NTransportStageType.MainCarriage.getEdifactCode());
        assertNull(NTransportStageType.OnCarriage.getEdifactCode());
        assertNull(NTransportStageType.PreCarriage.getEdifactCode());
    }

    @Test
    void testResolveEdifactCodeWithNull() {
        assertNull(NTransportStageType.resolveEdifactCode(null));
    }

    @Test
    void testResolveEdifactCodeWithNonNullThrowsNPE() {
        // The method has a bug - it calls .equals() on null getEdifactCode() values
        // This test verifies the actual behavior (NPE) rather than expected behavior
        assertThrows(NullPointerException.class, () -> {
            NTransportStageType.resolveEdifactCode("SOMEECODE");
        });
    }

    @Test
    void testGetXMLCodeReturnsNull() {
        // Since setXMLCode is never called, xmlCode should be null
        assertNull(NTransportStageType.MainCarriage.getXMLCode());
        assertNull(NTransportStageType.OnCarriage.getXMLCode());
        assertNull(NTransportStageType.PreCarriage.getXMLCode());
    }

    @Test
    void testSetXMLCode() {
        // Test that setXMLCode works correctly
        NTransportStageType.MainCarriage.setXMLCode("MC");
        assertEquals("MC", NTransportStageType.MainCarriage.getXMLCode());
        
        // Reset to avoid side effects
        NTransportStageType.MainCarriage.setXMLCode(null);
    }

    @Test
    void testResolveXMLCodeWithNull() {
        assertNull(NTransportStageType.resolveXMLCode(null));
    }

    @Test
    void testResolveXMLCodeWithNonNullThrowsNPE() {
        // The method has a bug - it calls .equals() on null getXMLCode() values
        // This test verifies the actual behavior (NPE) rather than expected behavior
        assertThrows(NullPointerException.class, () -> {
            NTransportStageType.resolveXMLCode("SOMEXMLCODE");
        });
    }

    @Test
    void testResolveXMLCodeWithMatchingCode() {
        // Set XML codes and test resolution
        NTransportStageType.MainCarriage.setXMLCode("MC");
        NTransportStageType.OnCarriage.setXMLCode("OC");
        NTransportStageType.PreCarriage.setXMLCode("PC");
        
        assertEquals(NTransportStageType.MainCarriage, NTransportStageType.resolveXMLCode("MC"));
        assertEquals(NTransportStageType.OnCarriage, NTransportStageType.resolveXMLCode("OC"));
        assertEquals(NTransportStageType.PreCarriage, NTransportStageType.resolveXMLCode("PC"));
        
        // Reset to avoid side effects
        NTransportStageType.MainCarriage.setXMLCode(null);
        NTransportStageType.OnCarriage.setXMLCode(null);
        NTransportStageType.PreCarriage.setXMLCode(null);
    }

    @Test
    void testValueOfMethod() {
        // Test enum valueOf method
        assertEquals(NTransportStageType.MainCarriage, NTransportStageType.valueOf("MainCarriage"));
        assertEquals(NTransportStageType.OnCarriage, NTransportStageType.valueOf("OnCarriage"));
        assertEquals(NTransportStageType.PreCarriage, NTransportStageType.valueOf("PreCarriage"));
    }

    @Test
    void testValueOfWithInvalidName() {
        assertThrows(IllegalArgumentException.class, () -> {
            NTransportStageType.valueOf("InvalidValue");
        });
    }
}

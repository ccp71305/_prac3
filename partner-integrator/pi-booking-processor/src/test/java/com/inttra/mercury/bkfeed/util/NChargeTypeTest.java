package com.inttra.mercury.bkfeed.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.inttra.mercury.common.exception.EException;

class NChargeTypeTest {

    @BeforeEach
    void setUp() {
        // Ensure all XML codes are reset before each test
        for (NChargeType chargeType : NChargeType.values()) {
            chargeType.setXMLCode(null);
        }
    }

    @AfterEach
    void tearDown() {
        // Clean up after each test
        for (NChargeType chargeType : NChargeType.values()) {
            chargeType.setXMLCode(null);
        }
    }

    @Test
    void testEnumValues() {
        NChargeType[] values = NChargeType.values();
        assertEquals(7, values.length);
        
        assertEquals(NChargeType.BasicFreight, values[0]);
        assertEquals(NChargeType.DestinationPortCharges, values[1]);
        assertEquals(NChargeType.OriginPortCharges, values[2]);
        assertEquals(NChargeType.DestinationHaulageCharges, values[3]);
        assertEquals(NChargeType.AllCharges, values[4]);
        assertEquals(NChargeType.OriginHaulageCharges, values[5]);
        assertEquals(NChargeType.AdditionalCharges, values[6]);
    }

    @Test
    void testGetCode() {
        assertEquals(2, NChargeType.BasicFreight.getCode());
        assertEquals(4, NChargeType.DestinationPortCharges.getCode());
        assertEquals(6, NChargeType.OriginPortCharges.getCode());
        assertEquals(3, NChargeType.DestinationHaulageCharges.getCode());
        assertEquals(7, NChargeType.AllCharges.getCode());
        assertEquals(5, NChargeType.OriginHaulageCharges.getCode());
        assertEquals(1, NChargeType.AdditionalCharges.getCode());
    }

    @Test
    void testGetName() {
        assertEquals("BasicFreight", NChargeType.BasicFreight.getName());
        assertEquals("DestinationPortCharges", NChargeType.DestinationPortCharges.getName());
        assertEquals("OriginPortCharges", NChargeType.OriginPortCharges.getName());
        assertEquals("DestinationHaulageCharges", NChargeType.DestinationHaulageCharges.getName());
        assertEquals("AllCharges", NChargeType.AllCharges.getName());
        assertEquals("OriginHaulageCharges", NChargeType.OriginHaulageCharges.getName());
        assertEquals("AdditionalCharges", NChargeType.AdditionalCharges.getName());
    }

    @Test
    void testResolveWithValidCode() {
        assertEquals(NChargeType.BasicFreight, NChargeType.resolve(2));
        assertEquals(NChargeType.DestinationPortCharges, NChargeType.resolve(4));
        assertEquals(NChargeType.OriginPortCharges, NChargeType.resolve(6));
        assertEquals(NChargeType.DestinationHaulageCharges, NChargeType.resolve(3));
        assertEquals(NChargeType.AllCharges, NChargeType.resolve(7));
        assertEquals(NChargeType.OriginHaulageCharges, NChargeType.resolve(5));
        assertEquals(NChargeType.AdditionalCharges, NChargeType.resolve(1));
    }

    @Test
    void testResolveWithNullCode() {
        assertNull(NChargeType.resolve((Integer) null));
    }

    @Test
    void testResolveWithInvalidCode() {
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            NChargeType.resolve(999);
        });
        assertTrue(exception.getMessage().contains("NChargeType : Invalid Code:999"));
    }

    @Test
    void testResolveWithZeroCode() {
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            NChargeType.resolve(0);
        });
        assertTrue(exception.getMessage().contains("NChargeType : Invalid Code:0"));
    }

    @Test
    void testResolveWithNegativeCode() {
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            NChargeType.resolve(-1);
        });
        assertTrue(exception.getMessage().contains("NChargeType : Invalid Code:-1"));
    }

    @Test
    void testResolveByNameWithValidName() throws EException {
        assertEquals(NChargeType.BasicFreight, NChargeType.resolve("BasicFreight"));
        assertEquals(NChargeType.DestinationPortCharges, NChargeType.resolve("DestinationPortCharges"));
        assertEquals(NChargeType.OriginPortCharges, NChargeType.resolve("OriginPortCharges"));
        assertEquals(NChargeType.DestinationHaulageCharges, NChargeType.resolve("DestinationHaulageCharges"));
        assertEquals(NChargeType.AllCharges, NChargeType.resolve("AllCharges"));
        assertEquals(NChargeType.OriginHaulageCharges, NChargeType.resolve("OriginHaulageCharges"));
        assertEquals(NChargeType.AdditionalCharges, NChargeType.resolve("AdditionalCharges"));
    }

    @Test
    void testResolveByNameWithNullName() throws EException {
        assertNull(NChargeType.resolve((String) null));
    }

    @Test
    void testResolveByNameWithInvalidName() {
        EException exception = assertThrows(EException.class, () -> {
            NChargeType.resolve("InvalidName");
        });
        assertTrue(exception.getMessage().contains("Unable to resolve NChargeType InvalidName"));
    }

    @Test
    void testGetDescriptionReturnsNull() {
        // Since setDescription is private and never called, description should be null
        assertNull(NChargeType.BasicFreight.getDescription());
        assertNull(NChargeType.DestinationPortCharges.getDescription());
        assertNull(NChargeType.AdditionalCharges.getDescription());
    }

    @Test
    void testGetEdifactCodeReturnsNull() {
        // Since setEdifactCode is private and never called, edifactCode should be null
        assertNull(NChargeType.BasicFreight.getEdifactCode());
        assertNull(NChargeType.DestinationPortCharges.getEdifactCode());
        assertNull(NChargeType.AdditionalCharges.getEdifactCode());
    }

    @Test
    void testResolveEdifactCodeWithNull() {
        assertNull(NChargeType.resolveEdifactCode(null));
    }

    @Test
    void testResolveEdifactCodeWithNonNullThrowsNPE() {
        // The method has a bug - it calls .equals() on null getEdifactCode() values
        // This test verifies the actual behavior (NPE) rather than expected behavior
        assertThrows(NullPointerException.class, () -> {
            NChargeType.resolveEdifactCode("SOMECODE");
        });
    }

    @Test
    void testGetXMLCodeReturnsNull() {
        // Since setXMLCode is never called, xmlCode should be null
        assertNull(NChargeType.BasicFreight.getXMLCode());
        assertNull(NChargeType.DestinationPortCharges.getXMLCode());
        assertNull(NChargeType.AdditionalCharges.getXMLCode());
    }

    @Test
    void testSetXMLCode() {
        // Test that setXMLCode works correctly
        NChargeType.BasicFreight.setXMLCode("BF");
        assertEquals("BF", NChargeType.BasicFreight.getXMLCode());
    }

    @Test
    void testResolveXMLCodeWithNull() {
        assertNull(NChargeType.resolveXMLCode(null));
    }

    @Test
    void testResolveXMLCodeWithNonNullThrowsNPE() {
        // The method has a bug - it calls .equals() on null getXMLCode() values
        // This test verifies the actual behavior (NPE) rather than expected behavior
        assertThrows(NullPointerException.class, () -> {
            NChargeType.resolveXMLCode("SOMEXMLCODE");
        });
    }

    @Test
    void testResolveXMLCodeWithMatchingCode() {
        // Set XML codes for ALL enum values to avoid NPE during iteration
        NChargeType.BasicFreight.setXMLCode("BF");
        NChargeType.DestinationPortCharges.setXMLCode("DPC");
        NChargeType.OriginPortCharges.setXMLCode("OPC");
        NChargeType.DestinationHaulageCharges.setXMLCode("DHC");
        NChargeType.AllCharges.setXMLCode("AC");
        NChargeType.OriginHaulageCharges.setXMLCode("OHC");
        NChargeType.AdditionalCharges.setXMLCode("ADC");
        
        assertEquals(NChargeType.BasicFreight, NChargeType.resolveXMLCode("BF"));
        assertEquals(NChargeType.DestinationPortCharges, NChargeType.resolveXMLCode("DPC"));
        assertEquals(NChargeType.AdditionalCharges, NChargeType.resolveXMLCode("ADC"));
    }

    @Test
    void testValueOfMethod() {
        // Test enum valueOf method
        assertEquals(NChargeType.BasicFreight, NChargeType.valueOf("BasicFreight"));
        assertEquals(NChargeType.DestinationPortCharges, NChargeType.valueOf("DestinationPortCharges"));
        assertEquals(NChargeType.OriginPortCharges, NChargeType.valueOf("OriginPortCharges"));
        assertEquals(NChargeType.AdditionalCharges, NChargeType.valueOf("AdditionalCharges"));
    }

    @Test
    void testValueOfWithInvalidName() {
        assertThrows(IllegalArgumentException.class, () -> {
            NChargeType.valueOf("InvalidValue");
        });
    }

    @Test
    void testAllEnumConstantsHaveUniqueCode() {
        NChargeType[] values = NChargeType.values();
        for (int i = 0; i < values.length; i++) {
            for (int j = i + 1; j < values.length; j++) {
                assertNotEquals(values[i].getCode(), values[j].getCode(),
                        "Duplicate code found: " + values[i].getName() + " and " + values[j].getName());
            }
        }
    }
}

package com.inttra.mercury.sifeed.alias;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

public class NAliasTypeTest {

    // ==================== Tests for enum values and codes ====================

    @Test
    public void testGetCode_ShouldReturnCorrectCodeForEachEnumValue() {
        assertEquals(1, NAliasType.Company.getCode());
        assertEquals(2, NAliasType.Geography.getCode());
        assertEquals(3, NAliasType.CompanyUIAlias.getCode());
        assertEquals(4, NAliasType.GeographyUIAlias.getCode());
        assertEquals(5, NAliasType.CountryISOCode.getCode());
        assertEquals(9, NAliasType.PayAdjReasonCode.getCode());
        assertEquals(10, NAliasType.ChargeCodeAlias.getCode());
        assertEquals(11, NAliasType.ContainerType.getCode());
        assertEquals(12, NAliasType.DisputeCode.getCode());
        assertEquals(13, NAliasType.SharedAlias.getCode());
    }

    // ==================== Tests for resolve(Integer code) ====================

    @Test
    public void testResolveByCode_WithValidCodes_ShouldReturnCorrectEnumValues() {
        assertEquals(NAliasType.Company, NAliasType.resolve(1));
        assertEquals(NAliasType.Geography, NAliasType.resolve(2));
        assertEquals(NAliasType.CompanyUIAlias, NAliasType.resolve(3));
        assertEquals(NAliasType.GeographyUIAlias, NAliasType.resolve(4));
        assertEquals(NAliasType.CountryISOCode, NAliasType.resolve(5));
        assertEquals(NAliasType.PayAdjReasonCode, NAliasType.resolve(9));
        assertEquals(NAliasType.ChargeCodeAlias, NAliasType.resolve(10));
        assertEquals(NAliasType.ContainerType, NAliasType.resolve(11));
        assertEquals(NAliasType.DisputeCode, NAliasType.resolve(12));
        assertEquals(NAliasType.SharedAlias, NAliasType.resolve(13));
    }

    @Test
    public void testResolveByCode_WithInvalidCode_ShouldThrowRuntimeException() {
        RuntimeException exception = assertThrows(RuntimeException.class, () -> NAliasType.resolve(999));
        assertEquals("NAliasType : Invalid Code:999", exception.getMessage());
    }

    @Test
    public void testResolveByCode_WithUnusedCode_ShouldThrowRuntimeException() {
        // Codes 6, 7, 8 are not used
        RuntimeException exception = assertThrows(RuntimeException.class, () -> NAliasType.resolve(6));
        assertEquals("NAliasType : Invalid Code:6", exception.getMessage());
    }

    // ==================== Tests for resolve(String name) ====================

    @Test
    public void testResolveByName_WithValidNames_ShouldReturnCorrectEnumValues() {
        assertEquals(NAliasType.Company, NAliasType.resolve("Company"));
        assertEquals(NAliasType.Geography, NAliasType.resolve("Geography"));
        assertEquals(NAliasType.CompanyUIAlias, NAliasType.resolve("CompanyUIAlias"));
        assertEquals(NAliasType.GeographyUIAlias, NAliasType.resolve("GeographyUIAlias"));
        assertEquals(NAliasType.CountryISOCode, NAliasType.resolve("CountryISOCode"));
        assertEquals(NAliasType.PayAdjReasonCode, NAliasType.resolve("PayAdjReasonCode"));
        assertEquals(NAliasType.ChargeCodeAlias, NAliasType.resolve("ChargeCodeAlias"));
        assertEquals(NAliasType.ContainerType, NAliasType.resolve("ContainerType"));
        assertEquals(NAliasType.DisputeCode, NAliasType.resolve("DisputeCode"));
        assertEquals(NAliasType.SharedAlias, NAliasType.resolve("SharedAlias"));
    }

    @Test
    public void testResolveByName_WithInvalidName_ShouldThrowRuntimeException() {
        RuntimeException exception = assertThrows(RuntimeException.class, () -> NAliasType.resolve("InvalidName"));
        assertEquals("Unable to resolve alias type InvalidName", exception.getMessage());
    }

    @Test
    public void testResolveByName_WithWrongCase_ShouldThrowRuntimeException() {
        // Enum valueOf is case-sensitive
        RuntimeException exception = assertThrows(RuntimeException.class, () -> NAliasType.resolve("company"));
        assertEquals("Unable to resolve alias type company", exception.getMessage());
    }

    // ==================== Tests for setCode ====================

    @Test
    public void testSetCode_ShouldUpdateCode() {
        NAliasType aliasType = NAliasType.Company;
        int originalCode = aliasType.getCode();
        
        aliasType.setCode(100);
        assertEquals(100, aliasType.getCode());
        
        // Reset to original value to avoid affecting other tests
        aliasType.setCode(originalCode);
    }

    // ==================== Tests for enum completeness ====================

    @Test
    public void testValues_ShouldReturnAllEnumValues() {
        assertEquals(10, NAliasType.values().length);
    }
}

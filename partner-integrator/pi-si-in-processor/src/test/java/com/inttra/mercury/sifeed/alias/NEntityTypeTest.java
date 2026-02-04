package com.inttra.mercury.sifeed.alias;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

public class NEntityTypeTest {

    // ==================== Tests for enum values and codes ====================

    @Test
    public void testGetCode_ShouldReturnCorrectCodeForEachEnumValue() {
        assertEquals(1, NEntityType.User.getCode());
        assertEquals(2, NEntityType.Organization.getCode());
        assertEquals(32, NEntityType.Geography.getCode());
        assertEquals(48, NEntityType.Carrier.getCode());
        assertEquals(60, NEntityType.Charge.getCode());
    }

    // ==================== Tests for resolve(Integer code) ====================

    @Test
    public void testResolveByCode_WithValidCodes_ShouldReturnCorrectEnumValues() {
        assertEquals(NEntityType.User, NEntityType.resolve(1));
        assertEquals(NEntityType.Organization, NEntityType.resolve(2));
        assertEquals(NEntityType.Geography, NEntityType.resolve(32));
        assertEquals(NEntityType.Carrier, NEntityType.resolve(48));
        assertEquals(NEntityType.Charge, NEntityType.resolve(60));
    }

    @Test
    public void testResolveByCode_WithInvalidCode_ShouldThrowRuntimeException() {
        RuntimeException exception = assertThrows(RuntimeException.class, () -> NEntityType.resolve(999));
        assertEquals("NEntityType : Invalid Code:999", exception.getMessage());
    }

    @Test
    public void testResolveByCode_WithUnusedCode_ShouldThrowRuntimeException() {
        RuntimeException exception = assertThrows(RuntimeException.class, () -> NEntityType.resolve(10));
        assertEquals("NEntityType : Invalid Code:10", exception.getMessage());
    }

    // ==================== Tests for resolve(String name) ====================

    @Test
    public void testResolveByName_WithValidNames_ShouldReturnCorrectEnumValues() {
        assertEquals(NEntityType.User, NEntityType.resolve("User"));
        assertEquals(NEntityType.Organization, NEntityType.resolve("Organization"));
        assertEquals(NEntityType.Geography, NEntityType.resolve("Geography"));
        assertEquals(NEntityType.Carrier, NEntityType.resolve("Carrier"));
        assertEquals(NEntityType.Charge, NEntityType.resolve("Charge"));
    }

    @Test
    public void testResolveByName_WithInvalidName_ShouldThrowRuntimeException() {
        RuntimeException exception = assertThrows(RuntimeException.class, () -> NEntityType.resolve("InvalidName"));
        assertEquals("Unable to resolve entity type InvalidName", exception.getMessage());
    }

    @Test
    public void testResolveByName_WithWrongCase_ShouldThrowRuntimeException() {
        RuntimeException exception = assertThrows(RuntimeException.class, () -> NEntityType.resolve("user"));
        assertEquals("Unable to resolve entity type user", exception.getMessage());
    }

    // ==================== Tests for setCode ====================

    @Test
    public void testSetCode_ShouldUpdateCode() {
        NEntityType entityType = NEntityType.User;
        int originalCode = entityType.getCode();
        
        entityType.setCode(100);
        assertEquals(100, entityType.getCode());
        
        // Reset to original value
        entityType.setCode(originalCode);
    }

    // ==================== Tests for enum completeness ====================

    @Test
    public void testValues_ShouldReturnAllEnumValues() {
        assertEquals(5, NEntityType.values().length);
    }
}

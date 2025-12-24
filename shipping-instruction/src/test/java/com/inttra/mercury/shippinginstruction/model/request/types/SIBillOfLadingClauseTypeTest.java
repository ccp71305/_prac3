package com.inttra.mercury.shippinginstruction.model.request.types;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Test class for SIBillOfLadingClauseType.
 * Covers constructor, field, and method logic, including edge cases.
 */
class SIBillOfLadingClauseTypeTest {


    @ParameterizedTest
    @DisplayName("Test getById returns correct enum for all ids")
    @org.junit.jupiter.params.provider.MethodSource("allEnumValues")
    void testGetById(SIBillOfLadingClauseType clause) {
        // The id is not exposed, so use getById with ordinal+1 as string (since ids are "01", "02", ...)
        // But we can use getDescription to verify
        SIBillOfLadingClauseType found = SIBillOfLadingClauseType.getById(getIdForClause(clause));
        assertEquals(clause, found);
    }

    @ParameterizedTest
    @DisplayName("Test getDescription returns expected value for all enums")
    @org.junit.jupiter.params.provider.MethodSource("allEnumValues")
    void testGetDescription(SIBillOfLadingClauseType clause) {
        assertNotNull(clause.getDescription());
        assertFalse(clause.getDescription().isEmpty());
    }

    @Test
    @DisplayName("Test getById returns null for invalid id")
    void testGetByIdInvalid() {
        assertNull(SIBillOfLadingClauseType.getById("INVALID"));
        assertNull(SIBillOfLadingClauseType.getById("99"));
        assertNull(SIBillOfLadingClauseType.getById(""));
        assertNull(SIBillOfLadingClauseType.getById(null));
    }

    /**
     * Helper to provide all enum values for parameterized tests.
     */
    static java.util.stream.Stream<SIBillOfLadingClauseType> allEnumValues() {
        return java.util.Arrays.stream(SIBillOfLadingClauseType.values());
    }

    /**
     * Helper to get the id for a clause (by reflection, since id is private and not exposed).
     */
    private static String getIdForClause(SIBillOfLadingClauseType clause) {
        try {
            java.lang.reflect.Field idField = SIBillOfLadingClauseType.class.getDeclaredField("id");
            idField.setAccessible(true);
            return (String) idField.get(clause);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    @DisplayName("Test all enum values are unique and mapped")
    void testAllEnumValuesMapped() {
        java.util.Set<String> ids = new java.util.HashSet<>();
        for (SIBillOfLadingClauseType clause : SIBillOfLadingClauseType.values()) {
            String id = getIdForClause(clause);
            assertNotNull(id);
            assertTrue(ids.add(id), "Duplicate id: " + id);
            assertEquals(clause, SIBillOfLadingClauseType.getById(id));
        }
    }


    @Test
    @DisplayName("Test toString returns enum name")
    void testToString() {
        for (SIBillOfLadingClauseType clause : SIBillOfLadingClauseType.values()) {
            String str = clause.toString();
            assertTrue(str.contains(clause.name()));
        }
    }
}

package com.inttra.mercury.audittrail.service;

import com.inttra.mercury.audittrail.model.AuditTrail;
import com.inttra.mercury.audittrail.model.CompareField;
import com.inttra.mercury.audittrail.model.Field;
import com.inttra.mercury.auth.model.InttraPrincipal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("ComparableObject - Unit Tests")
class ComparableObjectUnitTest {

    // Concrete implementation for testing the abstract class
    static class TestComparableObject extends ComparableObject<TestComparableObject> {
        @CompareField(displayName = "Test Name")
        private String name;

        @CompareField(displayName = "Test List")
        private List<String> items;

        private String ignoredField;

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public List<String> getItems() { return items; }
        public void setItems(List<String> items) { this.items = items; }
        public String getIgnoredField() { return ignoredField; }
        public void setIgnoredField(String ignoredField) { this.ignoredField = ignoredField; }

        @Override
        public List<AuditTrail> getAuditTrailsOnUpdate(InttraPrincipal inttraPrincipal, TestComparableObject objectToCompare) {
            return Collections.emptyList();
        }

        @Override
        public List<AuditTrail> getAuditTrailsOnCreation(InttraPrincipal inttraPrincipal) {
            return Collections.emptyList();
        }

        @Override
        public List<AuditTrail> getAuditTrailsOnDeletion(InttraPrincipal inttraPrincipal) {
            return Collections.emptyList();
        }
    }

    private final TestComparableObject uut = new TestComparableObject();

    @Test
    @DisplayName("getStrValue - with null - should return EMPTY")
    void getStrValue_withNull_shouldReturnEmpty() {
        assertEquals("EMPTY", uut.getStrValue(null));
    }

    @Test
    @DisplayName("getStrValue - with String - should return string value")
    void getStrValue_withString_shouldReturnStringValue() {
        assertEquals("testValue", uut.getStrValue("testValue"));
    }

    @Test
    @DisplayName("getStrValue - with Collection - should return sorted comma separated string")
    void getStrValue_withCollection_shouldReturnSortedJoinedString() {
        List<String> list = Arrays.asList("banana", "apple", null, "cherry");
        assertEquals("apple, banana, cherry", uut.getStrValue(list));
    }

    @Test
    @DisplayName("compareField (Boolean) - with different values - should return false")
    void compareField_withDifferentValues_shouldReturnFalse() {
        assertFalse(uut.compareField("value1", "value2"));
    }

    @Test
    @DisplayName("compareField (Boolean) - with same values - should return true")
    void compareField_withSameValues_shouldReturnTrue() {
        assertTrue(uut.compareField("value", "value"));
    }

    @Test
    @DisplayName("compareField (Optional) - with same values - should return empty")
    void compareFieldOptional_withSameValues_shouldReturnEmpty() {
        Optional<Field> result = uut.compareField("same", "same", "field", "Display");
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("compareField (Optional) - with different values - should return Field object")
    void compareFieldOptional_withDifferentValues_shouldReturnField() {
        Optional<Field> result = uut.compareField("old", "new", "fieldName", "DisplayName");
        assertTrue(result.isPresent());
        assertEquals("fieldName", result.get().getName());
        assertEquals("DisplayName", result.get().getDisplayName());
        assertEquals("old", result.get().getPreviousValue());
        assertEquals("new", result.get().getNewValue());
    }

    @Test
    @DisplayName("compare - with both null - should return empty list")
    void compare_bothNull_shouldReturnEmptyList() {
        List<Field> result = uut.compare(null, null, TestComparableObject.class);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("compare - with previous null and new not null - should return Created field")
    void compare_created_shouldReturnCreatedField() {
        TestComparableObject newObj = new TestComparableObject();
        List<Field> result = uut.compare(null, newObj, TestComparableObject.class);
        assertEquals(1, result.size());
        assertEquals("Created", result.get(0).getName());
    }

    @Test
    @DisplayName("compare - with previous not null and new null - should return Deleted field")
    void compare_deleted_shouldReturnDeletedField() {
        TestComparableObject oldObj = new TestComparableObject();
        List<Field> result = uut.compare(oldObj, null, TestComparableObject.class);
        assertEquals(1, result.size());
        assertEquals("Deleted", result.get(0).getName());
    }

    @Test
    @DisplayName("compare - with field changes - should return difference list")
    void compare_withChanges_shouldReturnDiffList() {
        TestComparableObject oldObj = new TestComparableObject();
        oldObj.setName("oldName");
        oldObj.setItems(Arrays.asList("A", "B"));
        oldObj.setIgnoredField("ignoredOld");

        TestComparableObject newObj = new TestComparableObject();
        newObj.setName("newName");
        newObj.setItems(Arrays.asList("B", "C"));
        newObj.setIgnoredField("ignoredNew");

        List<Field> result = uut.compare(oldObj, newObj, TestComparableObject.class);
        
        // Items ignored in compare count if size is same but order/values differ as per getStrValue
        // name changed, items changed. Ignored field should not be here.
        assertEquals(2, result.size());
        assertTrue(result.stream().anyMatch(f -> "Test Name".equals(f.getDisplayName())));
        assertTrue(result.stream().anyMatch(f -> "Test List".equals(f.getDisplayName())));
        assertFalse(result.stream().anyMatch(f -> "ignoredField".equals(f.getName())));
    }

    @Test
    @DisplayName("compare - with null objectClass - should throw exception")
    void compare_nullClass_shouldThrowException() {
        assertThrows(NullPointerException.class, () -> uut.compare(null, null, null));
    }

    @Test
    @DisplayName("getObject (private) - when getter fails - should return null")
    void getObject_reflectionFailure_shouldReturnNull() {
        // This tests the catch block in the private getObject method
        // We can trigger this by having a field with @CompareField but no getter
        class BadObject extends ComparableObject<BadObject> {
            @CompareField(displayName = "No Getter")
            private String secret;

            @Override public List<AuditTrail> getAuditTrailsOnUpdate(InttraPrincipal p, BadObject o) { return null; }
            @Override public List<AuditTrail> getAuditTrailsOnCreation(InttraPrincipal p) { return null; }
            @Override public List<AuditTrail> getAuditTrailsOnDeletion(InttraPrincipal p) { return null; }
        }

        BadObject oldObj = new BadObject();
        BadObject newObj = new BadObject();
        List<Field> result = new BadObject().compare(oldObj, newObj, BadObject.class);
        
        // Should not crash, just return empty because getObject returns null and compareField returns empty for null/null
        assertTrue(result.isEmpty());
    }
}

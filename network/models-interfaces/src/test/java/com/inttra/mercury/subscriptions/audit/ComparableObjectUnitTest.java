package com.inttra.mercury.subscriptions.audit;

import com.inttra.mercury.auth.model.InttraPrincipal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

@DisplayName("ComparableObject - Unit Tests")
class ComparableObjectUnitTest {

    @Test
    @DisplayName("compareField - with different values - should return field with differences")
    void compareField_withDifferentValues_shouldReturnFieldWithDifferences() {
        // Arrange
        TestComparableObject obj = new TestComparableObject();

        // Act
        Optional<Field> result = obj.compareField("oldValue", "newValue", "fieldName", "Display Name");

        // Assert
        assertThat(result).isPresent();
        assertThat(result.get().getName()).isEqualTo("fieldName");
        assertThat(result.get().getDisplayName()).isEqualTo("Display Name");
        assertThat(result.get().getPreviousValue()).isEqualTo("oldValue");
        assertThat(result.get().getNewValue()).isEqualTo("newValue");
    }

    @Test
    @DisplayName("compareField - with same values - should return empty optional")
    void compareField_withSameValues_shouldReturnEmptyOptional() {
        // Arrange
        TestComparableObject obj = new TestComparableObject();

        // Act
        Optional<Field> result = obj.compareField("sameValue", "sameValue", "fieldName", "Display Name");

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("compareField - with both null - should return empty optional")
    void compareField_withBothNull_shouldReturnEmptyOptional() {
        // Arrange
        TestComparableObject obj = new TestComparableObject();

        // Act
        Optional<Field> result = obj.compareField(null, null, "fieldName", "Display Name");

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("compareField - with previous null and new value - should return field")
    void compareField_withPreviousNullAndNewValue_shouldReturnField() {
        // Arrange
        TestComparableObject obj = new TestComparableObject();

        // Act
        Optional<Field> result = obj.compareField(null, "newValue", "fieldName", "Display Name");

        // Assert
        assertThat(result).isPresent();
        assertThat(result.get().getPreviousValue()).isEqualTo("EMPTY");
        assertThat(result.get().getNewValue()).isEqualTo("newValue");
    }

    @Test
    @DisplayName("compareField - with previous value and new null - should return field")
    void compareField_withPreviousValueAndNewNull_shouldReturnField() {
        // Arrange
        TestComparableObject obj = new TestComparableObject();

        // Act
        Optional<Field> result = obj.compareField("oldValue", null, "fieldName", "Display Name");

        // Assert
        assertThat(result).isPresent();
        assertThat(result.get().getPreviousValue()).isEqualTo("oldValue");
        assertThat(result.get().getNewValue()).isEqualTo("EMPTY");
    }

    @Test
    @DisplayName("compareField - with collections - should return sorted comma-separated string")
    void compareField_withCollections_shouldReturnSortedCommaSeparatedString() {
        // Arrange
        TestComparableObject obj = new TestComparableObject();
        List<String> oldList = Arrays.asList("banana", "apple", "cherry");
        List<String> newList = Arrays.asList("apple", "banana", "cherry");

        // Act
        Optional<Field> result = obj.compareField(oldList, newList, "listField", "List Display");

        // Assert
        // Both should be sorted the same way, so they should be equal
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("compareField - with different collections - should detect difference")
    void compareField_withDifferentCollections_shouldDetectDifference() {
        // Arrange
        TestComparableObject obj = new TestComparableObject();
        List<String> oldList = Arrays.asList("apple", "banana");
        List<String> newList = Arrays.asList("apple", "cherry");

        // Act
        Optional<Field> result = obj.compareField(oldList, newList, "listField", "List Display");

        // Assert
        assertThat(result).isPresent();
        assertThat(result.get().getPreviousValue()).contains("apple", "banana");
        assertThat(result.get().getNewValue()).contains("apple", "cherry");
    }

    @Test
    @DisplayName("compareField boolean - with same values - should return true")
    void compareFieldBoolean_withSameValues_shouldReturnTrue() {
        // Arrange
        TestComparableObject obj = new TestComparableObject();

        // Act
        boolean result = obj.compareField("value1", "value1");

        // Assert
        assertThat(result).isTrue();
    }

    @Test
    @DisplayName("compareField boolean - with different values - should return false")
    void compareFieldBoolean_withDifferentValues_shouldReturnFalse() {
        // Arrange
        TestComparableObject obj = new TestComparableObject();

        // Act
        boolean result = obj.compareField("value1", "value2");

        // Assert
        assertThat(result).isFalse();
    }

    @Test
    @DisplayName("compareField boolean - with both null - should return true")
    void compareFieldBoolean_withBothNull_shouldReturnTrue() {
        // Arrange
        TestComparableObject obj = new TestComparableObject();

        // Act
        boolean result = obj.compareField(null, null);

        // Assert
        assertThat(result).isTrue();
    }

    @Test
    @DisplayName("compareField boolean - with one null - should return false")
    void compareFieldBoolean_withOneNull_shouldReturnFalse() {
        // Arrange
        TestComparableObject obj = new TestComparableObject();

        // Act
        boolean result1 = obj.compareField(null, "value");
        boolean result2 = obj.compareField("value", null);

        // Assert
        assertThat(result1).isFalse();
        assertThat(result2).isFalse();
    }

    @Test
    @DisplayName("getStrValue - with null - should return EMPTY")
    void getStrValue_withNull_shouldReturnEMPTY() {
        // Arrange
        TestComparableObject obj = new TestComparableObject();

        // Act
        String result = obj.getStrValue(null);

        // Assert
        assertThat(result).isEqualTo("EMPTY");
    }

    @Test
    @DisplayName("getStrValue - with string - should return string")
    void getStrValue_withString_shouldReturnString() {
        // Arrange
        TestComparableObject obj = new TestComparableObject();

        // Act
        String result = obj.getStrValue("testValue");

        // Assert
        assertThat(result).isEqualTo("testValue");
    }

    @Test
    @DisplayName("getStrValue - with integer - should return string representation")
    void getStrValue_withInteger_shouldReturnStringRepresentation() {
        // Arrange
        TestComparableObject obj = new TestComparableObject();

        // Act
        String result = obj.getStrValue(123);

        // Assert
        assertThat(result).isEqualTo("123");
    }

    @Test
    @DisplayName("getStrValue - with empty collection - should return empty string")
    void getStrValue_withEmptyCollection_shouldReturnEmptyString() {
        // Arrange
        TestComparableObject obj = new TestComparableObject();

        // Act
        String result = obj.getStrValue(Collections.emptyList());

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("getStrValue - with collection - should return sorted comma-separated string")
    void getStrValue_withCollection_shouldReturnSortedCommaSeparatedString() {
        // Arrange
        TestComparableObject obj = new TestComparableObject();
        List<String> list = Arrays.asList("cherry", "apple", "banana");

        // Act
        String result = obj.getStrValue(list);

        // Assert
        assertThat(result).isEqualTo("apple, banana, cherry");
    }

    @Test
    @DisplayName("getStrValue - with collection containing nulls - should filter nulls")
    void getStrValue_withCollectionContainingNulls_shouldFilterNulls() {
        // Arrange
        TestComparableObject obj = new TestComparableObject();
        List<String> list = Arrays.asList("apple", null, "banana", null);

        // Act
        String result = obj.getStrValue(list);

        // Assert
        assertThat(result).isEqualTo("apple, banana");
    }

    @Test
    @DisplayName("compare - with both null - should return empty list")
    void compare_withBothNull_shouldReturnEmptyList() {
        // Arrange
        TestComparableObject obj = new TestComparableObject();

        // Act
        List<Field> result = obj.compare(null, null, TestEntity.class);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("compare - with null class - should throw NullPointerException")
    void compare_withNullClass_shouldThrowNullPointerException() {
        // Arrange
        TestComparableObject obj = new TestComparableObject();
        TestEntity entity = new TestEntity("test", 123);

        // Act & Assert
        assertThrows(NullPointerException.class, () -> {
            obj.compare(entity, entity, null);
        });
    }

    @Test
    @DisplayName("compare - with previous null and new object - should return Created field and field differences")
    void compare_withPreviousNullAndNewObject_shouldReturnCreatedField() {
        // Arrange
        TestComparableObject obj = new TestComparableObject();
        TestEntity newEntity = new TestEntity("test", 123);

        // Act
        List<Field> result = obj.compare(null, newEntity, TestEntity.class);

        // Assert
        // Should return Created field + all field comparisons (name, value, tags)
        assertThat(result).hasSizeGreaterThanOrEqualTo(1);
        Field createdField = result.stream()
                .filter(f -> f.getName().equals("Created"))
                .findFirst()
                .orElse(null);
        assertThat(createdField).isNotNull();
        assertThat(createdField.getDisplayName()).isEqualTo("Created");
    }

    @Test
    @DisplayName("compare - with previous object and new null - should return Deleted field and field differences")
    void compare_withPreviousObjectAndNewNull_shouldReturnDeletedField() {
        // Arrange
        TestComparableObject obj = new TestComparableObject();
        TestEntity oldEntity = new TestEntity("test", 123);

        // Act
        List<Field> result = obj.compare(oldEntity, null, TestEntity.class);

        // Assert
        // Should return Deleted field + all field comparisons (name, value, tags)
        assertThat(result).hasSizeGreaterThanOrEqualTo(1);
        Field deletedField = result.stream()
                .filter(f -> f.getName().equals("Deleted"))
                .findFirst()
                .orElse(null);
        assertThat(deletedField).isNotNull();
        assertThat(deletedField.getDisplayName()).isEqualTo("Deleted");
    }

    @Test
    @DisplayName("compare - with same objects - should return empty list")
    void compare_withSameObjects_shouldReturnEmptyList() {
        // Arrange
        TestComparableObject obj = new TestComparableObject();
        TestEntity entity1 = new TestEntity("test", 123);
        TestEntity entity2 = new TestEntity("test", 123);

        // Act
        List<Field> result = obj.compare(entity1, entity2, TestEntity.class);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("compare - with different objects - should return list of differences")
    void compare_withDifferentObjects_shouldReturnListOfDifferences() {
        // Arrange
        TestComparableObject obj = new TestComparableObject();
        TestEntity oldEntity = new TestEntity("oldName", 100);
        TestEntity newEntity = new TestEntity("newName", 200);

        // Act
        List<Field> result = obj.compare(oldEntity, newEntity, TestEntity.class);

        // Assert
        assertThat(result).hasSize(2);
        
        // Check name field
        Field nameField = result.stream()
                .filter(f -> f.getName().equals("name"))
                .findFirst()
                .orElse(null);
        assertThat(nameField).isNotNull();
        assertThat(nameField.getDisplayName()).isEqualTo("Entity Name");
        assertThat(nameField.getPreviousValue()).isEqualTo("oldName");
        assertThat(nameField.getNewValue()).isEqualTo("newName");

        // Check value field
        Field valueField = result.stream()
                .filter(f -> f.getName().equals("value"))
                .findFirst()
                .orElse(null);
        assertThat(valueField).isNotNull();
        assertThat(valueField.getDisplayName()).isEqualTo("Entity Value");
        assertThat(valueField.getPreviousValue()).isEqualTo("100");
        assertThat(valueField.getNewValue()).isEqualTo("200");
    }

    @Test
    @DisplayName("compare - with only one field different - should return single difference")
    void compare_withOnlyOneFieldDifferent_shouldReturnSingleDifference() {
        // Arrange
        TestComparableObject obj = new TestComparableObject();
        TestEntity oldEntity = new TestEntity("sameName", 100);
        TestEntity newEntity = new TestEntity("sameName", 200);

        // Act
        List<Field> result = obj.compare(oldEntity, newEntity, TestEntity.class);

        // Assert
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getName()).isEqualTo("value");
        assertThat(result.get(0).getPreviousValue()).isEqualTo("100");
        assertThat(result.get(0).getNewValue()).isEqualTo("200");
    }

    @Test
    @DisplayName("compare - with fields without CompareField annotation - should ignore them")
    void compare_withFieldsWithoutCompareFieldAnnotation_shouldIgnoreThem() {
        // Arrange
        TestComparableObject obj = new TestComparableObject();
        TestEntity oldEntity = new TestEntity("oldName", 100);
        oldEntity.setIgnoredField("oldIgnored");
        TestEntity newEntity = new TestEntity("newName", 200);
        newEntity.setIgnoredField("newIgnored");

        // Act
        List<Field> result = obj.compare(oldEntity, newEntity, TestEntity.class);

        // Assert
        // ignoredField should not be in the result
        assertThat(result).hasSize(2);
        assertThat(result).noneMatch(f -> f.getName().equals("ignoredField"));
    }

    @Test
    @DisplayName("compare - with collection fields - should detect differences")
    void compare_withCollectionFields_shouldDetectDifferences() {
        // Arrange
        TestComparableObject obj = new TestComparableObject();
        TestEntity oldEntity = new TestEntity("name", 100);
        oldEntity.setTags(Arrays.asList("tag1", "tag2"));
        
        TestEntity newEntity = new TestEntity("name", 100);
        newEntity.setTags(Arrays.asList("tag1", "tag3"));

        // Act
        List<Field> result = obj.compare(oldEntity, newEntity, TestEntity.class);

        // Assert
        assertThat(result).hasSize(1);
        Field tagsField = result.get(0);
        assertThat(tagsField.getName()).isEqualTo("tags");
        assertThat(tagsField.getDisplayName()).isEqualTo("Tags");
    }

    @Test
    @DisplayName("compare - with null field values - should handle gracefully")
    void compare_withNullFieldValues_shouldHandleGracefully() {
        // Arrange
        TestComparableObject obj = new TestComparableObject();
        TestEntity oldEntity = new TestEntity(null, 100);
        TestEntity newEntity = new TestEntity("newName", 100);

        // Act
        List<Field> result = obj.compare(oldEntity, newEntity, TestEntity.class);

        // Assert
        assertThat(result).hasSize(1);
        Field nameField = result.get(0);
        assertThat(nameField.getName()).isEqualTo("name");
        assertThat(nameField.getPreviousValue()).isEqualTo("EMPTY");
        assertThat(nameField.getNewValue()).isEqualTo("newName");
    }

    @Test
    @DisplayName("compare - with class having no annotated fields - should return empty list")
    void compare_withClassHavingNoAnnotatedFields_shouldReturnEmptyList() {
        // Arrange
        TestComparableObjectWithoutAnnotations obj = new TestComparableObjectWithoutAnnotations();
        TestEntityWithoutAnnotations entity1 = new TestEntityWithoutAnnotations("test");
        TestEntityWithoutAnnotations entity2 = new TestEntityWithoutAnnotations("different");

        // Act
        List<Field> result = obj.compare(entity1, entity2, TestEntityWithoutAnnotations.class);

        // Assert
        assertThat(result).isEmpty();
    }

    // Test implementation of ComparableObject
    private static class TestComparableObject extends ComparableObject<TestEntity> {
        @Override
        public List<AuditTrail> getAuditTrailsOnUpdate(InttraPrincipal inttraPrincipal, TestEntity objectToCompare) {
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

    // Test implementation for entity without annotations
    private static class TestComparableObjectWithoutAnnotations extends ComparableObject<TestEntityWithoutAnnotations> {
        @Override
        public List<AuditTrail> getAuditTrailsOnUpdate(InttraPrincipal inttraPrincipal, TestEntityWithoutAnnotations objectToCompare) {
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

    // Test entity class
    public static class TestEntity {
        @CompareField(displayName = "Entity Name")
        private String name;

        @CompareField(displayName = "Entity Value")
        private Integer value;

        @CompareField(displayName = "Tags")
        private List<String> tags;

        // Field without annotation - should be ignored
        private String ignoredField;

        public TestEntity() {
        }

        public TestEntity(String name, Integer value) {
            this.name = name;
            this.value = value;
            this.tags = new ArrayList<>();
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public Integer getValue() {
            return value;
        }

        public void setValue(Integer value) {
            this.value = value;
        }

        public List<String> getTags() {
            return tags;
        }

        public void setTags(List<String> tags) {
            this.tags = tags;
        }

        public String getIgnoredField() {
            return ignoredField;
        }

        public void setIgnoredField(String ignoredField) {
            this.ignoredField = ignoredField;
        }
    }

    // Test entity without any CompareField annotations
    public static class TestEntityWithoutAnnotations {
        private String field;

        public TestEntityWithoutAnnotations(String field) {
            this.field = field;
        }

        public String getField() {
            return field;
        }

        public void setField(String field) {
            this.field = field;
        }
    }
}
